package edu.modelos.saboresya.dominio.parametros;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * PATRÓN SINGLETON (P3). Reúne los parámetros de toda la aplicación y el consecutivo de pedidos.
 *
 * Por qué es necesario: el consecutivo debe ser UNO solo para todo el sistema; si hubiera dos
 * instancias, dos pedidos podrían recibir el mismo número. Los parámetros (monto mínimo,
 * máximo de platos, edad mínima) tienen así una única fuente de verdad.
 *
 * Instancia creada al cargar la clase (segura entre hilos) y consecutivo atómico.
 */
public final class ParametrosApp {

    private static final ParametrosApp INSTANCIA = new ParametrosApp();

    private final AtomicInteger consecutivo = new AtomicInteger();

    private ParametrosApp() {
    }

    public static ParametrosApp getInstance() {
        return INSTANCIA;
    }

    public int siguienteIdPedido() {
        return consecutivo.incrementAndGet();
    }

    /** Monto mínimo (en pesos) que deben sumar los platos de un pedido. */
    public int montoMinimo() {
        return 20_000;
    }

    /** Máximo de platos (unidades) por pedido. */
    public int maxPlatos() {
        return 15;
    }

    /** Edad mínima para pedir productos restringidos (licor). */
    public int edadMinima() {
        return 18;
    }
}
