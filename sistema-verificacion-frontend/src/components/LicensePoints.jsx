import { CreditCard } from 'lucide-react'

// Etiqueta de la fuente de los puntos (de dónde se obtuvieron).
const FUENTES = {
  ANT_LIVE: { texto: 'En vivo desde la ANT', clase: 'badge--ok' },
  CACHE: { texto: 'Servido desde caché', clase: 'badge--info' },
  NO_DISPONIBLE: { texto: 'ANT no disponible', clase: 'badge--warn' },
}

// Tarjeta con los puntos de la licencia (consulta ANT, con respaldo en caché).
export function LicensePoints({ puntos, fuente }) {
  if (puntos === null || puntos === undefined) return null

  const fuenteInfo = FUENTES[fuente]
  const disponible = Number(puntos) >= 0

  const max = 30
  const valor = Math.max(0, Math.min(max, Number(puntos)))
  const porcentaje = (valor / max) * 100

  let estado = 'ok'
  let etiqueta = 'Licencia en buen estado'
  if (valor <= 10) {
    estado = 'danger'
    etiqueta = 'Puntaje crítico'
  } else if (valor <= 20) {
    estado = 'warn'
    etiqueta = 'Puntaje moderado'
  }

  return (
    <article className={`result-card points points--${disponible ? estado : 'warn'}`}>
      <div className="result-card__head">
        <div className="result-card__icon result-card__icon--license">
          <CreditCard size={22} strokeWidth={2} />
        </div>
        <div>
          <h3>Puntos de licencia</h3>
          <span className="result-card__sub">Agencia Nacional de Tránsito (ANT)</span>
        </div>
        {fuenteInfo && <span className={`badge ${fuenteInfo.clase}`}>{fuenteInfo.texto}</span>}
      </div>

      {disponible ? (
        <>
          <div className="points__score">
            <span className="points__value">{valor}</span>
            <span className="points__max">/ {max} pts</span>
          </div>

          <div className="points__bar">
            <div className="points__bar-fill" style={{ width: `${porcentaje}%` }} />
          </div>

          <span className="points__label">{etiqueta}</span>
        </>
      ) : (
        <p className="points__label">
          No se pudieron obtener los puntos: la ANT está caída y no existe un valor en caché aún.
        </p>
      )}
    </article>
  )
}
