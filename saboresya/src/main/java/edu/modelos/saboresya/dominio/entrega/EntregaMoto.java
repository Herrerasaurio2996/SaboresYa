package edu.modelos.saboresya.dominio.entrega;

/** Entrega en moto: rápida, sin restricciones de tamaño. */
public class EntregaMoto implements TipoEntrega {

    @Override
    public String nombre() {
        return "MOTO";
    }

    @Override
    public int costo() {
        return 6_000;
    }

    @Override
    public int minutosEstimados() {
        return 30;
    }
}
