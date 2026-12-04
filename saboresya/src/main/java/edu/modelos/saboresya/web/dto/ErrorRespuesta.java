package edu.modelos.saboresya.web.dto;

/** Forma única de todos los errores de la API: {"error": "..."}. */
public record ErrorRespuesta(String error) {
}
