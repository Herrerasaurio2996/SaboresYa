package edu.modelos.saboresya.dominio.entrega;

import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;

/** Entrega en bicicleta: más barata y lenta; por capacidad de carga admite pocos platos. */
public class EntregaBicicleta implements TipoEntrega {

    private static final int MAX_PLATOS = 5;

    @Override
    public String nombre() {
        return "BICICLETA";
    }

    @Override
    public int costo() {
        return 3_500;
    }

    @Override
    public int minutosEstimados() {
        return 45;
    }

    @Override
    public void validar(int cantidadPlatos) {
        if (cantidadPlatos > MAX_PLATOS) {
            throw new SolicitudInvalidaException(
                    "La entrega en bicicleta admite máximo " + MAX_PLATOS + " platos");
        }
    }
}
