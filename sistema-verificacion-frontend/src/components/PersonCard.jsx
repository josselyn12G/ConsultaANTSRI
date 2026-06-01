import { User } from 'lucide-react'
import { Field } from './Field.jsx'

// Tarjeta con la información de la persona natural (catastro SRI).
export function PersonCard({ contribuyente }) {
  if (!contribuyente) return null

  const fechas = contribuyente.informacionFechasContribuyente || {}

  return (
    <article className="result-card">
      <div className="result-card__head">
        <div className="result-card__icon result-card__icon--person">
          <User size={22} strokeWidth={2} />
        </div>
        <div>
          <h3>{contribuyente.razonSocial || 'Contribuyente'}</h3>
          <span className="result-card__sub">RUC {contribuyente.numeroRuc}</span>
        </div>
        <span className={`badge ${contribuyente.estadoContribuyenteRuc === 'ACTIVO' ? 'badge--ok' : 'badge--warn'}`}>
          {contribuyente.estadoContribuyenteRuc || '—'}
        </span>
      </div>

      <div className="result-card__grid">
        <Field label="Tipo de contribuyente" value={contribuyente.tipoContribuyente} />
        <Field label="Régimen" value={contribuyente.regimen} />
        <Field label="Actividad económica" value={contribuyente.actividadEconomicaPrincipal} wide />
        <Field label="Obligado a llevar contabilidad" value={contribuyente.obligadoLlevarContabilidad} />
        <Field label="Agente de retención" value={contribuyente.agenteRetencion} />
        <Field label="Contribuyente especial" value={contribuyente.contribuyenteEspecial} />
        <Field label="Inicio de actividades" value={fechas.fechaInicioActividades} />
      </div>
    </article>
  )
}
