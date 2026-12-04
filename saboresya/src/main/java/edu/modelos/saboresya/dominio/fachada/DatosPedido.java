package edu.modelos.saboresya.dominio.fachada;

import java.util.List;

/**
 * Datos que el cliente envía para crear un pedido. Edad, propina y notas son opcionales (null).
 * La capa web convertirá su DTO a este registro.
 */
public record DatosPedido(int restauranteId, List<DatosItem> items, String tipoEntrega, String tipoCliente,
                          Integer edadCliente, Integer propina, String notas) {
}
