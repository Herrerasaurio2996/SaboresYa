package edu.modelos.saboresya.web.dto;

import edu.modelos.saboresya.dominio.modelo.Plato;

/** Plato de la carta de un restaurante (F1), con sus banderas de disponibilidad y restricción. */
public record PlatoRespuesta(int id, String nombre, int precio, boolean restringido, boolean disponible) {

    public static PlatoRespuesta de(Plato p) {
        return new PlatoRespuesta(p.id(), p.nombre(), p.precioBase(), p.restringido(), p.disponible());
    }
}
