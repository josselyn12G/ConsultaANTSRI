import axios from 'axios'

// Cliente del API hacia el backend Spring Boot.
// En desarrollo, Vite hace proxy de /api -> http://localhost:8080 (ver vite.config.js).
const api = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

// FASE 1: valida contribuyente / persona natural y devuelve la información de la persona (SRI).
export async function verificarPersona({ email, ruc }) {
  const { data } = await api.post('/verify/persona', { email, ruc })
  return data
}

// FASE 2: devuelve la información del vehículo (SRI) y los puntos de la licencia (ANT).
export async function verificarVehiculo({ ruc, placa }) {
  const { data } = await api.post('/verify/vehiculo', { ruc, placa })
  return data
}
