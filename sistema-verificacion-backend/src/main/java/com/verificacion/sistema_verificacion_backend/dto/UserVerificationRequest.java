package com.verificacion.sistema_verificacion_backend.dto;

import lombok.Data;

@Data
public class UserVerificationRequest {
    private String email;
    private String ruc;
    private String placa;
}
