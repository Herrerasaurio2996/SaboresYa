package edu.modelos.saboresya.web.dto;

import edu.modelos.saboresya.dominio.modelo.Pedido;

import java.util.List;

/** Pedido tal como lo ve el cliente de la API. */
public record PedidoRespuesta(int id, String estado, String restaurante, String tipoCliente, String entrega,
                              int minutosEstimados, List<ItemRespuesta> items, int subtotal, int envio,
                              int descuento, int propina, int total, String notas) {

    public record ItemRespuesta(String descripcion, int cantidad, int subtotal) {
    }

    public static PedidoRespuesta de(Pedido p) {
        List<ItemRespuesta> items = p.items().stream()
                .map(i -> new ItemRespuesta(i.producto().descripcion(), i.cantidad(), i.subtotal()))
                .toList();
        return new PedidoRespuesta(p.id(), p.estado().nombre(), p.restaurante().nombre(), p.tipoCliente(),
                p.entrega().nombre(), p.entrega().minutosEstimados(), items, p.desglose().subtotal(),
                p.desglose().envio(), p.desglose().descuento(), p.propina(), p.total(), p.notas());
    }
}
