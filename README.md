# SISTEMA CONTROL RFID - Metamorfosis

Sistema de administración integral para el **Gimnasio Metamorfosis** con control de acceso mediante **RFID**. Permite gestionar socios, membresías, pagos, tarjetas RFID y registrar automáticamente la asistencia de los socios al leer su tarjeta en el lector físico (ESP32 + RC522).

## Arquitectura

| Componente | Tecnología | Carpeta |
|---|---|---|
| Backend (API REST) | Java 17 + Spring Boot 3.4 | [`back-meta/`](back-meta) |
| Frontend (panel web) | React 19 + Vite + Tailwind CSS | [`front_metamorfosis/`](front_metamorfosis) |
| Firmware del lector | MicroPython (ESP32 + RC522, por USB) | [`Codigo de implentacion_esp32_rfid/`](Codigo%20de%20implentacion_esp32_rfid) |
| Base de datos | PostgreSQL (script de creación y datos) | [`implementacion de la base de datos/`](implementacion%20de%20la%20base%20de%20datos) |

Flujo de acceso RFID:

```
Tarjeta  ->  ESP32 + RC522  ->  Puerto USB (serie, línea "UID:XXXXXXXX")
        ->  Backend (lee el puerto)  ->  Valida tarjeta/socio/membresía
        ->  Registra asistencia  ->  API REST  ->  Panel web (React)
```

## Requisitos previos

- **JDK 17** (Eclipse Adoptium).
- **Node.js** 18 o superior.
- **PostgreSQL** (probado con la versión 18) en `localhost:5432`.
- **ESP32 + lector RC522** (opcional, solo para el control de acceso físico).
- MicroPython + Thonny para cargar el firmware en el ESP32.

## Puesta en marcha

### 1. Base de datos

Crea la base de datos ejecutando el script incluido en `implementacion de la base de datos/database_metamorfosis.txt` (contiene las tablas, índices y datos de ejemplo). Consulta también `implementacion de la base de datos/INSTRUCCIONES.txt`.

Configuración usada por defecto por el backend (ver [`back-meta/src/main/resources/application.properties`](back-meta/src/main/resources/application.properties)):

```
spring.datasource.url=jdbc:postgresql://localhost:5432/metamorfosis_db
spring.datasource.username=postgres
spring.datasource.password=ROOT
```

### 2. Backend

```
cd back-meta
gradlew.bat bootRun        # Windows
./gradlew bootRun          # Linux / macOS
```

El backend queda disponible en `http://localhost:8777`.

### 3. Frontend

```
cd front_metamorfosis
npm install
npm run dev
```

El panel web queda disponible en `http://localhost:5173` (consume la API vía `/api`, redirigida al backend).

### 4. Lector RFID (ESP32)

1. Conecta el ESP32 por USB.
2. Abre Thonny y guarda `Codigo de implentacion_esp32_rfid/esp32_rfid_usb_micropython/main.py` en el dispositivo como **`main.py`**.
3. Cierra Thonny (libera el puerto serie para que el backend pueda leerlo).
4. El ESP32 envía por USB, una vez por tarjeta, la línea `UID:XXXXXXXX` que el backend interpreta.

Cableado estándar del RC522: `SCK=18  MISO=19  MOSI=23  SS/SDA=5  RST=22  VCC=3V3`.

> El puerto serie se configura en `application.properties` (`rfid.serial.port`, por defecto `COM4`).

## Credenciales de acceso

Al iniciar por primera vez, el backend crea automáticamente los usuarios (`DataInitializer`). La contraseña de todos es **`metamorfosis-2026`**:

| Rol | Correo |
|---|---|
| Administrador | `admin@metamorfosis.local` |
| Recepcionista | `recepcion@metamorfosis.local` |
| Entrenador | `entrenador@metamorfosis.local` |

## Funcionalidades principales

- Autenticación con JWT y control de acceso por roles (ADMIN, RECEPCIONISTA, ENTRENADOR).
- Gestión de **socios**, **membresías**, **pagos** y **tarjetas RFID**.
- **Control de acceso RFID** en tiempo real y registro de **asistencias**.
- **Dashboard** con estadísticas y listados de accesos recientes.
- **Reportes** y bitácora de operaciones.

## Estructura del repositorio

```
back-meta/                           API REST (Spring Boot)
  src/main/java/com/metamorfosis/    config, controller, dto, entity, mapper, repository, security, service
  src/main/resources/                application.properties
front_metamorfosis/                  Panel web (React + Vite)
  src/                               components, pages, layouts, routes, services, data, hooks
Codigo de implentacion_esp32_rfid/   Firmware MicroPython del lector
implementacion de la base de datos/  Script SQL y guía de instalación
```

## Seguridad

El archivo `application.properties` incluye credenciales de desarrollo (contraseña de la base de datos, secreto JWT y clave del dispositivo RFID). **Cámbialas antes de desplegar en un entorno real.**
