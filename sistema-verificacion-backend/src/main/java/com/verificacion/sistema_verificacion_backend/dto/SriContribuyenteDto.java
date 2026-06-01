package com.verificacion.sistema_verificacion_backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SriContribuyenteDto {
    private String numeroRuc;
    private String razonSocial;
    private String estadoContribuyenteRuc;
    private String actividadEconomicaPrincipal;
    private String tipoContribuyente;
    private String regimen;
    private String categoria;
    private String obligadoLlevarContabilidad;
    private String agenteRetencion;
    private String contribuyenteEspecial;
    // Objeto interno
    private InformacionFechasDto informacionFechasContribuyente;
    private String representantesLegales;
    private String motivoCancelacionSuspension;
    private String contribuyenteFantasma;
    private String transaccionesInexistente;
}
