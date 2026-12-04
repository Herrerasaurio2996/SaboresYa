package edu.modelos.saboresya.dominio.pago;

/** Respuesta de la pasarela externa, en SU formato: un código ("00" = aprobada) y un texto. */
public record RespuestaExterna(String codigo, String descripcion) {
}
