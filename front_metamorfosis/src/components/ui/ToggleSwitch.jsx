function ToggleSwitch({ enabled, onChange }) {
  return (
    <button
      type="button"
      onClick={() => onChange(!enabled)}
      className={`relative inline-flex h-7 w-14 items-center rounded-full transition ${enabled ? 'bg-gradient-to-r from-accent-blue to-accent-green' : 'bg-white/10'}`}
    >
      <span
        className={`inline-block h-5 w-5 transform rounded-full bg-white shadow-lg transition ${enabled ? 'translate-x-8' : 'translate-x-1'}`}
      />
    </button>
  )
}

export default ToggleSwitch
