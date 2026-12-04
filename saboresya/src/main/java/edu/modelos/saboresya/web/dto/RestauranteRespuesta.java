package edu.modelos.saboresya.web.dto;

import edu.modelos.saboresya.dominio.modelo.Restaurante;

/** Restaurante en el listado (F1), sin su carta. */
public record RestauranteRespuesta(int id, String nombre, String apertura, String cierre) {

    public static RestauranteRespuesta de(Restaurante r) {
        return new RestauranteRespuesta(r.id(), r.nombre(), r.apertura().toString(), r.cierre().toString());
    }
}
