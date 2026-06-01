// Celda reutilizable etiqueta + valor para las tarjetas de resultados.
export function Field({ label, value, wide }) {
  const display = value === null || value === undefined || value === '' ? '—' : String(value)
  return (
    <div className={`field ${wide ? 'field--wide' : ''}`}>
      <span className="field__label">{label}</span>
      <span className="field__value">{display}</span>
    </div>
  )
}
