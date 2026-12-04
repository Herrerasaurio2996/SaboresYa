package edu.modelos.saboresya.web.dto;

import edu.modelos.saboresya.dominio.fachada.DatosItem;
import edu.modelos.saboresya.dominio.fachada.DatosPedido;

import java.util.List;

/** Cuerpo del POST /api/pedidos. Edad, propina, notas y adiciones son opcionales. */
public record PedidoPeticion(int restauranteId, List<ItemPeticion> items, String tipoEntrega,
                             String tipoCliente, Integer edadCliente, Integer propina, String notas) {

    public record ItemPeticion(int platoId, int cantidad, List<String> adiciones) {
    }

    /** Traduce el DTO al registro que entiende la fachada. */
    public DatosPedido aDominio() {
        List<DatosItem> datos = items == null ? null : items.stream()
                .map(i -> new DatosItem(i.platoId(), i.cantidad(), i.adiciones()))
                .toList();
        return new DatosPedido(restauranteId, datos, tipoEntrega, tipoCliente, edadCliente, propina, notas);
    }
}
