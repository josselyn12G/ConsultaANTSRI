package com.verificacion.sistema_verificacion_backend.controller;

import com.verificacion.sistema_verificacion_backend.dto.UserVerificationRequest;
import com.verificacion.sistema_verificacion_backend.service.OrchestrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/verify")
@CrossOrigin(origins = "*") // Permite que React se conecte sin problemas de CORS
public class VerificationRestController {

    @Autowired
    private OrchestrationService orchestrationService;

    /**
     * FASE 1: el usuario ingresa correo + RUC. Validamos contribuyente / persona natural
     * y devolvemos la información de la persona desde el SRI.
     */
    @PostMapping("/persona")
    public ResponseEntity<Map<String, Object>> verifyPersona(@RequestBody UserVerificationRequest request) {
        System.out.println("== [Controller] FASE 1: Verificación de persona (SRI) ==");
        System.out.println("-> RUC/Cédula recibido: " + request.getRuc());

        Map<String, Object> respuesta = orchestrationService.verificarPersona(request.getRuc());
        respuesta.put("email", request.getEmail());
        return ResponseEntity.ok(respuesta);
    }

    /**
     * FASE 2: el usuario ingresa la matrícula. Devolvemos la información del vehículo (SRI)
     * y los puntos de la licencia (ANT, con respaldo en caché).
     */
    @PostMapping("/vehiculo")
    public ResponseEntity<Map<String, Object>> verifyVehiculo(@RequestBody UserVerificationRequest request) {
        System.out.println("== [Controller] FASE 2: Verificación de vehículo (SRI) + puntos (ANT) ==");
        System.out.println("-> RUC/Cédula recibido: " + request.getRuc());
        System.out.println("-> Matrícula/Placa recibida: " + request.getPlaca());

        Map<String, Object> respuesta = orchestrationService.verificarVehiculo(request.getRuc(), request.getPlaca());
        return ResponseEntity.ok(respuesta);
    }

    /**
     * Compatibilidad: verificación completa (persona + vehículo + ANT) en una sola llamada.
     */
    @PostMapping("/user")
    public ResponseEntity<Map<String, Object>> verifyUser(@RequestBody UserVerificationRequest request) {
        System.out.println("== [Controller] Petición integrada (Persona + Vehículo + ANT) ==");

        Map<String, Object> respuestaCompleta = orchestrationService.orquestarVerificacionCompleta(request.getRuc(), request.getPlaca());
        respuestaCompleta.put("email", request.getEmail());
        return ResponseEntity.ok(respuestaCompleta);
    }
}
