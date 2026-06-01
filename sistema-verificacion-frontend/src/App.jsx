import { useState } from 'react'
import { ShieldCheck } from 'lucide-react'
import { verificarPersona, verificarVehiculo } from './api.js'
import { PersonCard } from './components/PersonCard.jsx'
import { VehicleCard } from './components/VehicleCard.jsx'
import { LicensePoints } from './components/LicensePoints.jsx'

const PASOS = {
  DATOS: 1,     // correo + RUC  -> consulta persona
  VEHICULO: 2,  // muestra persona y pide la matrícula -> consulta vehículo + puntos
  RESULTADO: 3, // muestra persona + vehículo + puntos
}

export default function App() {
  const [paso, setPaso] = useState(PASOS.DATOS)
  const [email, setEmail] = useState('')
  const [ruc, setRuc] = useState('')
  const [placa, setPlaca] = useState('')

  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState(null)

  const [persona, setPersona] = useState(null)    // respuesta fase 1
  const [vehiculo, setVehiculo] = useState(null)  // respuesta fase 2

  // FASE 1: correo + RUC -> consulta la persona en el SRI
  async function consultarPersona(e) {
    e.preventDefault()
    setError(null)

    if (!/^\S+@\S+\.\S+$/.test(email)) {
      setError('Ingrese un correo electrónico válido.')
      return
    }
    if (!/^\d{10}(\d{3})?$/.test(ruc)) {
      setError('La cédula debe tener 10 dígitos o el RUC 13 dígitos.')
      return
    }

    setCargando(true)
    try {
      const data = await verificarPersona({ email, ruc })
      if (data.status === 'RECHAZADO') {
        setError(data.message || 'La verificación fue rechazada.')
        return
      }
      setPersona(data)
      setPaso(PASOS.VEHICULO)
    } catch (err) {
      const detalle = err?.response?.data?.message
      setError(detalle || 'No se pudo conectar con el servicio. ¿Está el backend activo en :8080?')
    } finally {
      setCargando(false)
    }
  }

  // FASE 2: matrícula -> consulta vehículo + puntos de licencia
  async function consultarVehiculo(e) {
    e.preventDefault()
    setError(null)

    if (!placa || placa.trim().length < 6) {
      setError('Ingrese una matrícula/placa válida.')
      return
    }

    setCargando(true)
    try {
      const data = await verificarVehiculo({ ruc, placa: placa.toUpperCase().trim() })
      setVehiculo(data)
      setPaso(PASOS.RESULTADO)
    } catch (err) {
      const detalle = err?.response?.data?.message
      setError(detalle || 'No se pudo obtener la información del vehículo. Intente nuevamente.')
    } finally {
      setCargando(false)
    }
  }

  function reiniciar() {
    setPaso(PASOS.DATOS)
    setEmail('')
    setRuc('')
    setPlaca('')
    setPersona(null)
    setVehiculo(null)
    setError(null)
  }

  return (
    <div className="app">
      <div className="bg-decor" aria-hidden="true">
        <span className="orb orb--1" />
        <span className="orb orb--2" />
        <span className="grid-lines" />
      </div>

      <header className="topbar">
        <div className="brand">
          <span className="brand__logo"><ShieldCheck size={22} strokeWidth={2.4} /></span>
          <span className="brand__name">Verifica<strong>EC</strong></span>
        </div>
        <span className="topbar__tag">SRI · ANT · Caché Cloud</span>
      </header>

      <main className="container">
        <section className="hero">
          <span className="hero__pill">Verificación ciudadana en tiempo real</span>
          <h1 className="hero__title">
            Consulta de <span className="grad">contribuyente, vehículo y licencia</span> en un solo lugar
          </h1>
          <p className="hero__lead">
            Validamos tu condición de persona natural en el catastro del SRI, obtenemos los datos de
            tu vehículo y consultamos los puntos de tu licencia en la ANT — con respaldo en caché para
            máxima disponibilidad.
          </p>
        </section>

        <section className="panel">
          <Stepper paso={paso} />

          {/* FASE 1 — Datos */}
          {paso === PASOS.DATOS && (
            <form className="form" onSubmit={consultarPersona}>
              <h2 className="form__title">Tus datos</h2>
              <p className="form__hint">Ingresa tu correo y tu número de cédula (RUC de persona natural).</p>

              <label className="input">
                <span>Correo electrónico</span>
                <input
                  type="email"
                  placeholder="nombre@correo.com"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  autoComplete="email"
                />
              </label>

              <label className="input">
                <span>Cédula / RUC</span>
                <input
                  type="text"
                  inputMode="numeric"
                  placeholder="1712345678 ó 1712345678001"
                  value={ruc}
                  onChange={(e) => setRuc(e.target.value.replace(/\D/g, ''))}
                  maxLength={13}
                />
              </label>

              {error && <p className="alert">{error}</p>}

              <button type="submit" className="btn btn--primary" disabled={cargando}>
                {cargando ? 'Consultando SRI…' : 'Verificar contribuyente'}
              </button>
            </form>
          )}

          {/* FASE 2 — Persona mostrada + pedir matrícula */}
          {paso === PASOS.VEHICULO && persona && (
            <div className="results">
              <div className="results__head">
                <div>
                  <span className="badge badge--ok">CONTRIBUYENTE VÁLIDO</span>
                  <h2 className="form__title">Información de la persona</h2>
                  <p className="form__hint">{persona.email} · {persona.info}</p>
                </div>
              </div>

              <PersonCard contribuyente={persona.contribuyente} />

              <form className="form form--inline" onSubmit={consultarVehiculo}>
                <h2 className="form__title">Ahora, tu vehículo</h2>
                <p className="form__hint">Ingresa la matrícula (placa) para consultar el vehículo y tus puntos.</p>

                <label className="input">
                  <span>Matrícula / Placa</span>
                  <input
                    type="text"
                    placeholder="PCD1234"
                    value={placa}
                    onChange={(e) => setPlaca(e.target.value.toUpperCase())}
                    maxLength={8}
                  />
                </label>

                {error && <p className="alert">{error}</p>}

                <div className="form__actions">
                  <button type="button" className="btn btn--ghost" onClick={reiniciar}>
                    Reiniciar
                  </button>
                  <button type="submit" className="btn btn--primary" disabled={cargando}>
                    {cargando ? 'Consultando…' : 'Consultar vehículo'}
                  </button>
                </div>
              </form>
            </div>
          )}

          {/* FASE 3 — Resultado completo */}
          {paso === PASOS.RESULTADO && persona && vehiculo && (
            <div className="results">
              <div className="results__head">
                <div>
                  <span className="badge badge--ok">APROBADO</span>
                  <h2 className="form__title">Resultado de la verificación</h2>
                  <p className="form__hint">{persona.email}</p>
                </div>
                <button type="button" className="btn btn--ghost" onClick={reiniciar}>
                  Nueva consulta
                </button>
              </div>

              <PersonCard contribuyente={persona.contribuyente} />
              <VehicleCard vehiculo={vehiculo.vehiculo} />
              <LicensePoints puntos={vehiculo.puntosLicencia} fuente={vehiculo.fuentePuntos} />
            </div>
          )}
        </section>
      </main>

      <footer className="footer">
        <p>Sistema de Verificación · Datos públicos SRI &amp; ANT · Patrón Cache-Aside (Redis Cloud)</p>
      </footer>
    </div>
  )
}

function Stepper({ paso }) {
  const pasos = [
    { id: PASOS.DATOS, label: 'Datos' },
    { id: PASOS.VEHICULO, label: 'Persona y vehículo' },
    { id: PASOS.RESULTADO, label: 'Resultado' },
  ]
  return (
    <ol className="stepper">
      {pasos.map((p) => (
        <li key={p.id} className={`stepper__item ${paso >= p.id ? 'is-active' : ''} ${paso > p.id ? 'is-done' : ''}`}>
          <span className="stepper__dot">{paso > p.id ? '✓' : p.id}</span>
          <span className="stepper__label">{p.label}</span>
        </li>
      ))}
    </ol>
  )
}
