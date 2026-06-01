# Sistema de Verificación — Frontend (React)

Interfaz web del sistema de verificación ciudadana **SRI + ANT**. Es un proyecto independiente,
hermano de `sistema-verificacion-backend`.

## Flujo (dos fases)

1. **Datos** — el usuario ingresa su correo y cédula/RUC → se consulta el SRI y se muestra la
   información de la **persona natural**.
2. **Vehículo** — con la persona ya validada, ingresa la matrícula (placa) → se muestran los datos
   del **vehículo** (matriculación SRI) y los **puntos de la licencia** (ANT, con respaldo en caché).

## Stack

- React 18 + Vite 6
- `axios` para las llamadas HTTP
- `lucide-react` para la iconografía

## Cómo ejecutar

Requiere el backend Spring Boot corriendo en `http://localhost:8080`.

```bash
# 1) Backend (en la carpeta sistema-verificacion-backend)
./mvnw spring-boot:run

# 2) Frontend (en esta carpeta)
npm install      # solo la primera vez
npm run dev      # abre http://localhost:5173
```

## Conexión con el backend

Vite hace **proxy** de `/api` hacia `http://localhost:8080` (ver `vite.config.js`),
por lo que no hay problemas de CORS en desarrollo. Llamadas usadas:

```
POST /api/v1/verify/persona    body: { email, ruc }          -> datos de la persona (SRI)
POST /api/v1/verify/vehiculo   body: { ruc, placa }          -> vehículo (SRI) + puntos (ANT)
```

El backend aplica el patrón **Cache-Aside** sobre Redis Cloud. Para la ANT (baja disponibilidad),
cada respuesta válida de puntos se guarda en caché con TTL largo; si la ANT se cae, los puntos se
devuelven desde la caché y se marca la fuente (`ANT_LIVE` / `CACHE` / `NO_DISPONIBLE`).
