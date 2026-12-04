package edu.modelos.saboresya.dominio.pago;

/**
 * PATRÓN ADAPTER (P5). Traduce la interfaz del dominio ({@link ProcesadorPago}: pesos, id de
 * pedido, resultado booleano) a la de la pasarela externa (centavos, referencia de texto, códigos).
 * Sin el patrón, el formato del tercero se filtraría por todo el dominio, y cambiar de pasarela
 * obligaría a editar la fachada; con él solo se escribe otro adaptador.
 */
public class AdaptadorPasarelaExterna implements ProcesadorPago {

    private static final String MONEDA = "COP";
    private static final String CODIGO_APROBADA = "00";

    private final PasarelaExterna pasarela;

    public AdaptadorPasarelaExterna(PasarelaExterna pasarela) {
        this.pasarela = pasarela;
    }

    @Override
    public ResultadoPago cobrar(int pedidoId, int montoPesos) {
        RespuestaExterna respuesta =
                pasarela.procesarTransaccion("SY-" + pedidoId, montoPesos * 100L, MONEDA);
        return new ResultadoPago(CODIGO_APROBADA.equals(respuesta.codigo()), respuesta.descripcion());
    }
}
