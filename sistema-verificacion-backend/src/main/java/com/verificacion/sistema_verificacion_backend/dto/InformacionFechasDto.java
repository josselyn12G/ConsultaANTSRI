package com.verificacion.sistema_verificacion_backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InformacionFechasDto {
    private String fechaInicioActividades;
    private String fechaCese;
    private String fechaReinicioActividades;
    private String fechaActualizacion;
}