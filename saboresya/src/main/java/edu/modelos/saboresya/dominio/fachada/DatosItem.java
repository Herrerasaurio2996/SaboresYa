package edu.modelos.saboresya.dominio.fachada;

import java.util.List;

/** Una línea pedida por el cliente: plato, cantidad y nombres de adiciones (puede ser null o vacía). */
public record DatosItem(int platoId, int cantidad, List<String> adiciones) {
}
