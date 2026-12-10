# ============================================================================
#  METAMORFOSIS CONTROL - LECTOR RFID POR USB (ESP32 + RC522) - MicroPython
# ============================================================================
#  Para cargar con THONNY:
#    1) Conecte el ESP32 por USB.
#    2) En Thonny: Archivo > Guardar como... > "Dispositivo MicroPython".
#    3) Guarde este archivo con el nombre  main.py  (asi se ejecuta solo al
#       encender el ESP32).
#    4) DESCONECTE Thonny (o cierre la consola serie) para que el backend
#       pueda leer el puerto USB. El ESP32 seguira ejecutando main.py solo.
#
#  Linea que se envia por USB (una por tarjeta):   UID:A1B2C3D4
#
#  Cableado estandar: SCK=18  MISO=19  MOSI=23  SS/SDA=5  RST=22  VCC=3V3
# ============================================================================

from machine import Pin, SPI
from time import sleep_ms, ticks_ms, ticks_diff

# --- Pines (cableado estandar SPI VSPI del ESP32) ---
SCK_PIN  = 18
MOSI_PIN = 23
MISO_PIN = 19
RST_PIN  = 22
CS_PIN   = 5

# --- Parametros ---
REBOTE_MS = 2500     # evita reenviar la misma tarjeta varias veces seguidas


class MFRC522:
    OK = 0
    ERR = 2

    REQIDL = 0x26

    def __init__(self, spi, cs, rst):
        self.spi = spi
        self.cs = cs
        self.rst = rst
        self.cs.value(1)
        self.rst.value(0)
        sleep_ms(50)
        self.rst.value(1)
        sleep_ms(50)
        self.init()

    # --- Acceso a registros ---
    def _wreg(self, reg, val):
        self.cs.value(0)
        self.spi.write(bytes([(reg << 1) & 0x7E, val & 0xFF]))
        self.cs.value(1)

    def _rreg(self, reg):
        self.cs.value(0)
        self.spi.write(bytes([((reg << 1) & 0x7E) | 0x80]))
        v = self.spi.read(1)[0]
        self.cs.value(1)
        return v

    def _sflags(self, reg, mask):
        self._wreg(reg, self._rreg(reg) | mask)

    def _cflags(self, reg, mask):
        self._wreg(reg, self._rreg(reg) & (~mask & 0xFF))

    # --- Comunicacion con la tarjeta ---
    def _tocard(self, cmd, send):
        recv = []
        bits = irq_en = wait_irq = n = 0
        stat = self.ERR

        if cmd == 0x0E:        # Authent
            irq_en = 0x12
            wait_irq = 0x10
        elif cmd == 0x0C:      # Transceive
            irq_en = 0x77
            wait_irq = 0x30

        self._wreg(0x02, irq_en | 0x80)
        self._cflags(0x04, 0x80)
        self._sflags(0x0A, 0x80)
        self._wreg(0x01, 0x00)

        for c in send:
            self._wreg(0x09, c)
        self._wreg(0x01, cmd)

        if cmd == 0x0C:
            self._sflags(0x0D, 0x80)

        i = 2000
        while True:
            n = self._rreg(0x04)
            i -= 1
            if not ((i != 0) and (n & 0x01) == 0 and (n & wait_irq) == 0):
                break

        self._cflags(0x0D, 0x80)

        if i != 0:
            if (self._rreg(0x06) & 0x1B) == 0x00:
                stat = self.OK
                if n & irq_en & 0x01:
                    stat = self.ERR
                elif cmd == 0x0C:
                    n = self._rreg(0x0A)
                    lbits = self._rreg(0x0C) & 0x07
                    bits = (n - 1) * 8 + lbits if lbits != 0 else n * 8
                    if n == 0:
                        n = 1
                    elif n > 16:
                        n = 16
                    for _ in range(n):
                        recv.append(self._rreg(0x09))
            else:
                stat = self.ERR

        return stat, recv, bits

    # --- Inicializacion ---
    def init(self):
        self.reset()

    def reset(self):
        self._wreg(0x01, 0x0F)      # Soft reset
        sleep_ms(50)
        self._wreg(0x2A, 0x8D)      # TModeReg
        self._wreg(0x2B, 0x3E)      # TPrescalerReg
        self._wreg(0x2D, 30)        # TReloadRegL
        self._wreg(0x2C, 0)         # TReloadRegH
        self._wreg(0x15, 0x40)      # TxASKReg
        self._wreg(0x11, 0x3D)      # ModeReg
        self.antenna_on()

    def antenna_on(self):
        if (self._rreg(0x14) & 0x03) != 0x03:
            self._sflags(0x14, 0x03)   # TxControlReg

    # --- Lectura de tarjeta ---
    def request(self, mode):
        self._wreg(0x0D, 0x07)     # BitFramingReg
        stat, recv, bits = self._tocard(0x0C, [mode])
        if stat != self.OK or bits != 0x10:
            stat = self.ERR
        return stat, bits

    def anticoll(self):
        ser_chk = 0
        ser = [0x93, 0x20]
        self._wreg(0x0D, 0x00)
        stat, recv, bits = self._tocard(0x0C, ser)
        if stat == self.OK:
            if len(recv) == 5:
                for i in range(4):
                    ser_chk ^= recv[i]
                if ser_chk != recv[4]:
                    stat = self.ERR
            else:
                stat = self.ERR
        return stat, recv

    def halt(self):
        self._wreg(0x0D, 0x00)
        self._tocard(0x0C, [0x50, 0x00])

    def read_uid(self):
        stat, _ = self.request(self.REQIDL)
        if stat != self.OK:
            return None
        stat, recv = self.anticoll()
        if stat != self.OK or len(recv) < 4:
            return None
        self.halt()
        return recv[:4]


def formatear(uid_bytes):
    return "".join("%02X" % b for b in uid_bytes)


def main():
    spi = SPI(1, baudrate=1000000, polarity=0, phase=0,
              sck=Pin(SCK_PIN), mosi=Pin(MOSI_PIN), miso=Pin(MISO_PIN))
    cs = Pin(CS_PIN, Pin.OUT)
    rst = Pin(RST_PIN, Pin.OUT)

    rdr = MFRC522(spi, cs, rst)

    print()
    print("=== METAMORFOSIS CONTROL - Lector RFID (USB) ===")
    print("Listo. Acerque una tarjeta al lector...")

    ultimo = ""
    ultima = 0

    while True:
        uid = rdr.read_uid()
        if uid:
            texto = formatear(uid)
            ahora = ticks_ms()
            if texto != ultimo or ticks_diff(ahora, ultima) > REBOTE_MS:
                ultimo = texto
                ultima = ahora
                # El backend lee esta linea por el puerto USB (serie)
                print("UID:" + texto)
        sleep_ms(200)


main()
