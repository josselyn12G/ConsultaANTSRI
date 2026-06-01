package com.verificacion.sistema_verificacion_backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.verificacion.sistema_verificacion_backend.client.AntServiceClient;
import com.verificacion.sistema_verificacion_backend.client.SriServiceClient;
import com.verificacion.sistema_verificacion_backend.dto.SriContribuyenteDto;
import com.verificacion.sistema_verificacion_backend.dto.VehiculoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class OrchestrationService {

    @Autowired
    private SriServiceClient sriServiceClient;

    @Autowired
    private AntServiceClient antServiceClient; // Inyectamos el cliente de la ANT

    @Autowired
    private CacheManagerService cacheManagerService;

    // Herramienta para convertir Maps a JSON String y viceversa
    private final ObjectMapper objectMapper = new ObjectMapper();

    // TTL de la respuesta consolidada (minutos)
    private static final long TTL_RESULTADO = 15;
    // TTL largo para los puntos de la ANT: nos permite seguir respondiendo aunque la ANT esté caída
    private static final long TTL_PUNTOS_ANT = 24 * 60; // 24 horas

    /* =========================================================================
     * FASE 1 — VERIFICACIÓN DE LA PERSONA (SRI)
     * Valida que el RUC sea contribuyente y persona natural, y devuelve sus datos.
     * ========================================================================= */
    public Map<String, Object> verificarPersona(String ruc) {
        String claveCache = "verificacion:persona:" + ruc;

        // PATRÓN CACHE-ASIDE: buscar primero en Redis
        Map<String, Object> desdeCache = leerMapaDeCache(claveCache);
        if (desdeCache != null) {
            System.out.println("-> [Orchestrator] CACHE HIT persona. Retornando datos del SRI desde Redis.");
            return desdeCache;
        }

        System.out.println("-> [Orchestrator] CACHE MISS persona. Consultando catastro del SRI.");
        Map<String, Object> resultado = new HashMap<>();

        // 1. Verificar que el RUC realmente exista como contribuyente
        if (!sriServiceClient.existePorNumeroRuc(ruc)) {
            resultado.put("status", "RECHAZADO");
            resultado.put("message", "El número ingresado no corresponde a un contribuyente registrado en el SRI.");
            return resultado;
        }

        // 2. Traer la información detallada y validar que sea PERSONA NATURAL
        SriContribuyenteDto contribuyente = sriServiceClient.obtenerDatosPersona(ruc);
        if (contribuyente == null || !"PERSONA NATURAL".equalsIgnoreCase(contribuyente.getTipoContribuyente())) {
            resultado.put("status", "RECHAZADO");
            resultado.put("message", "La verificación falló: el RUC no pertenece a una Persona Natural.");
            return resultado;
        }

        resultado.put("status", "APROBADO");
        resultado.put("contribuyente", contribuyente);
        resultado.put("info", "Contribuyente validado correctamente en el catastro del SRI.");

        // Guardar en caché la respuesta de la persona
        guardarMapaEnCache(claveCache, resultado, TTL_RESULTADO);
        return resultado;
    }

    /* =========================================================================
     * FASE 2 — VERIFICACIÓN DEL VEHÍCULO (SRI) + PUNTOS DE LICENCIA (ANT)
     * Devuelve los datos del vehículo y los puntos de la licencia.
     * ========================================================================= */
    public Map<String, Object> verificarVehiculo(String ruc, String placa) {
        String cedula = (ruc.length() == 13) ? ruc.substring(0, 10) : ruc;
        String claveCache = "verificacion:vehiculo:" + cedula + ":" + placa;

        // PATRÓN CACHE-ASIDE: buscar primero la respuesta armada en Redis
        Map<String, Object> desdeCache = leerMapaDeCache(claveCache);
        if (desdeCache != null) {
            System.out.println("-> [Orchestrator] CACHE HIT vehículo. Retornando vehículo + puntos desde Redis.");
            return desdeCache;
        }

        System.out.println("-> [Orchestrator] CACHE MISS vehículo. Consultando SRI vehicular y ANT.");
        Map<String, Object> resultado = new HashMap<>();

        // 1. Información del vehículo desde el catastro de matriculación del SRI
        VehiculoDto vehiculo = sriServiceClient.obtenerDatosVehiculo(placa);

        // 2. Puntos de la licencia en la ANT (con resiliencia ante baja disponibilidad)
        int puntos = obtenerPuntosConResiliencia(cedula, resultado);

        resultado.put("status", "APROBADO");
        resultado.put("vehiculo", vehiculo);
        resultado.put("puntosLicencia", puntos);
        resultado.put("info", "Consulta vehicular y de licencia procesada exitosamente.");

        // Guardar la respuesta consolidada del vehículo en caché
        guardarMapaEnCache(claveCache, resultado, TTL_RESULTADO);
        return resultado;
    }

    /**
     * Encapsula la resiliencia de la ANT: intenta la consulta en vivo y, si la ANT está caída,
     * devuelve los últimos puntos obtenidos desde la caché (patrón Cache-Aside para la ANT).
     */
    private int obtenerPuntosConResiliencia(String cedula, Map<String, Object> resultado) {
        String clavePuntosAnt = "ant:puntos:" + cedula;
        try {
            int puntos = antServiceClient.consultarPuntosLicenciaDesdeWeb(cedula);
            // Respuesta adecuada -> la guardamos en caché para futuras caídas de la ANT
            cacheManagerService.guardarEnCache(clavePuntosAnt, String.valueOf(puntos), TTL_PUNTOS_ANT);
            resultado.put("fuentePuntos", "ANT_LIVE");
            return puntos;
        } catch (Exception e) {
            System.out.println("-> [Orchestrator] ANT no disponible. Intentando servir puntos desde caché.");
            String puntosCache = cacheManagerService.obtenerDeCache(clavePuntosAnt);
            if (puntosCache != null) {
                resultado.put("fuentePuntos", "CACHE");
                return Integer.parseInt(puntosCache);
            }
            resultado.put("fuentePuntos", "NO_DISPONIBLE");
            return -1; // Sin dato disponible ni en vivo ni en caché
        }
    }

    /* =========================================================================
     * Compatibilidad: verificación completa en una sola llamada (endpoint /user)
     * ========================================================================= */
    public Map<String, Object> orquestarVerificacionCompleta(String ruc, String placa) {
        Map<String, Object> persona = verificarPersona(ruc);
        if (!"APROBADO".equals(persona.get("status"))) {
            return persona; // Rechazado en la fase de persona
        }

        Map<String, Object> vehiculo = verificarVehiculo(ruc, placa);

        Map<String, Object> resultadoFinal = new HashMap<>();
        resultadoFinal.put("status", "APROBADO");
        resultadoFinal.put("contribuyente", persona.get("contribuyente"));
        resultadoFinal.put("vehiculo", vehiculo.get("vehiculo"));
        resultadoFinal.put("puntosLicencia", vehiculo.get("puntosLicencia"));
        resultadoFinal.put("fuentePuntos", vehiculo.get("fuentePuntos"));
        resultadoFinal.put("info", "Consulta procesada exitosamente a través de los catastros gubernamentales.");
        return resultadoFinal;
    }

    /* ------------------------- Utilidades de caché ------------------------- */

    @SuppressWarnings("unchecked")
    private Map<String, Object> leerMapaDeCache(String clave) {
        String json = cacheManagerService.obtenerDeCache(clave);
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            System.out.println("Error al deserializar el JSON de la caché: " + e.getMessage());
            return null;
        }
    }

    private void guardarMapaEnCache(String clave, Map<String, Object> valor, long ttlMinutos) {
        try {
            cacheManagerService.guardarEnCache(clave, objectMapper.writeValueAsString(valor), ttlMinutos);
        } catch (Exception e) {
            System.out.println("Error al serializar el resultado para guardarlo en Redis: " + e.getMessage());
        }
    }
}
