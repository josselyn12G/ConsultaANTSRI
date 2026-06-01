import { Car } from 'lucide-react'
import { Field } from './Field.jsx'

// Tarjeta con la información del vehículo (catastro de matriculación SRI).
export function VehicleCard({ vehiculo }) {
  if (!vehiculo) return null

  const titulo = [vehiculo.descripcionMarca, vehiculo.descripcionModelo].filter(Boolean).join(' ')

  return (
    <article className="result-card">
      <div className="result-card__head">
        <div className="result-card__icon result-card__icon--car">
          <Car size={22} strokeWidth={2} />
        </div>
        <div>
          <h3>{titulo || 'Vehículo'}</h3>
          <span className="result-card__sub">Placa {vehiculo.numeroPlaca}</span>
        </div>
        {vehiculo.anioAuto && <span className="badge badge--info">{vehiculo.anioAuto}</span>}
      </div>

      <div className="result-card__grid">
        <Field label="Marca" value={vehiculo.descripcionMarca} />
        <Field label="Modelo" value={vehiculo.descripcionModelo} />
        <Field label="Clase" value={vehiculo.nombreClase} />
        <Field label="Color" value={vehiculo.colorVehiculo1} />
        <Field label="Cilindraje" value={vehiculo.cilindraje} />
        <Field label="País de origen" value={vehiculo.descripcionPais} />
        <Field label="Servicio" value={vehiculo.descripcionServicio} />
        <Field label="Cantón" value={vehiculo.descripcionCanton} />
        <Field label="Última matrícula" value={vehiculo.fechaUltimaMatricula} />
        <Field label="Caducidad matrícula" value={vehiculo.fechaCaducidadMatricula} />
        <Field label="Último año pagado" value={vehiculo.ultimoAnioPagado} />
        <Field label="Observación" value={vehiculo.observacion} wide />
      </div>
    </article>
  )
}
