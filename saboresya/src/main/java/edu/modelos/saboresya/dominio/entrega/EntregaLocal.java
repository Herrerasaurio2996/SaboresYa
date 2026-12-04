package edu.modelos.saboresya.dominio.entrega;

/** Recoger en el local: sin costo de envío. */
public class EntregaLocal implements TipoEntrega {

    @Override
    public String nombre() {
        return "RECOGER";
    }

    @Override
    public int costo() {
        return 0;
    }

    @Override
    public int minutosEstimados() {
        return 15;
    }
}
