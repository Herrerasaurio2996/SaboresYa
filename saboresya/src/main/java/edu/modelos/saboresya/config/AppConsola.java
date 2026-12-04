package edu.modelos.saboresya.config;

import edu.modelos.saboresya.dominio.excepcion.ConflictoException;
import edu.modelos.saboresya.dominio.excepcion.NoEncontradoException;
import edu.modelos.saboresya.dominio.excepcion.PagoRechazadoException;
import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;
import edu.modelos.saboresya.dominio.fachada.DatosItem;
import edu.modelos.saboresya.dominio.fachada.DatosPedido;
import edu.modelos.saboresya.dominio.fachada.SaboresYaFachada;
import edu.modelos.saboresya.dominio.modelo.Pedido;
import edu.modelos.saboresya.dominio.modelo.Plato;
import edu.modelos.saboresya.dominio.modelo.Restaurante;
import edu.modelos.saboresya.dominio.observador.CorreoSimulado;
import edu.modelos.saboresya.dominio.observador.NotificadorRestaurante;
import edu.modelos.saboresya.dominio.observador.ResumenVentas;
import edu.modelos.saboresya.dominio.parametros.ParametrosApp;
import edu.modelos.saboresya.dominio.reporte.ReporteGenerado;
import edu.modelos.saboresya.dominio.tarifa.DesgloseTarifa;
import edu.modelos.saboresya.dominio.tarifa.EstrategiaTarifa;
import edu.modelos.saboresya.dominio.tarifa.TarifaEnvioGratis;
import edu.modelos.saboresya.dominio.tarifa.TarifaNormal;
import edu.modelos.saboresya.dominio.tarifa.TarifaPremium;
import edu.modelos.saboresya.dominio.tarifa.TarifaPrimerPedido;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

/**
 * Prueba en consola del dominio, sin Spring (paso 2 del método: primero el dominio, después la web).
 * Ensambla el sistema con SaboresyaConfig (datos de ejemplo incluidos) y recorre los escenarios: pedido exitoso con
 * adiciones, errores de validación, transiciones de estado, pago aprobado y rechazado, resumen y
 * reportes. Cada comprobación imprime OK o FALLO; si hay algún FALLO el programa termina con código 1.
 *
 * Ejecutar: ver instrucciones al final de la respuesta (javac + java sobre src/main/java).
 */
public class AppConsola {

    private static int comprobaciones = 0;
    private static int fallos = 0;

    public static void main(String[] args) {
        NotificadorRestaurante notificador = new NotificadorRestaurante();
        CorreoSimulado correo = new CorreoSimulado();
        SaboresYaFachada fachada = ensamblar(notificador, correo);

        escenarioCatalogo(fachada);
        escenarioTarifas();
        Pedido exitoso = escenarioPedidoExitoso(fachada);
        escenarioErroresDeCreacion(fachada);
        escenarioEstados(fachada, exitoso);
        escenarioPago(fachada);
        escenarioResumenYReportes(fachada, notificador, correo);

        System.out.println();
        System.out.println("=== " + (comprobaciones - fallos) + "/" + comprobaciones + " comprobaciones OK ===");
        if (fallos > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------------
    // Ensamblaje: se reutiliza SaboresyaConfig como Java normal (sin arrancar Spring)
    // ---------------------------------------------------------------------

    private static SaboresYaFachada ensamblar(NotificadorRestaurante notificador, CorreoSimulado correo) {
        SaboresyaConfig cfg = new SaboresyaConfig();
        ParametrosApp parametros = cfg.parametros();
        // Reloj fijo a las 13:00 (hora de Bogotá) para que la prueba sea repetible.
        Clock reloj = Clock.fixed(Instant.parse("2026-12-02T18:00:00Z"), ZoneId.of("America/Bogota"));
        return cfg.fachada(cfg.catalogos(), cfg.armadorItems(), cfg.validaciones(parametros),
                cfg.procesadorPago(cfg.pasarelaExterna()), cfg.resumenVentas(), notificador, correo,
                parametros, reloj);
    }

    // ---------------------------------------------------------------------
    // Escenarios
    // ---------------------------------------------------------------------

    private static void escenarioCatalogo(SaboresYaFachada fachada) {
        titulo("F1 - Restaurantes y carta");
        for (Restaurante r : fachada.listarRestaurantes()) {
            System.out.println("  " + r.id() + ". " + r.nombre() + " (" + r.apertura() + "-" + r.cierre() + ")");
            for (Plato p : r.carta()) {
                System.out.println("       - " + p.id() + " " + p.nombre() + " $" + p.precioBase()
                        + (p.restringido() ? " [restringido]" : "") + (p.disponible() ? "" : " [agotado]"));
            }
        }
        comprobar("hay 3 restaurantes", fachada.listarRestaurantes().size() == 3);
        comprobar("la carta del restaurante 1 tiene 3 platos", fachada.consultarRestaurante(1).carta().size() == 3);
        esperarError("restaurante inexistente", NoEncontradoException.class,
                () -> fachada.consultarRestaurante(99));
    }

    /** Strategy: el mismo subtotal ($53.000) y envío en moto ($6.000) con cada tarifa. */
    private static void escenarioTarifas() {
        titulo("P9 - Strategy: mismo pedido, cuatro tarifas (platos $53.000 + moto $6.000)");
        verificarTarifa(new TarifaNormal(), 59_000);
        verificarTarifa(new TarifaEnvioGratis(50_000), 53_000);
        verificarTarifa(new TarifaPrimerPedido(20), 48_400);
        verificarTarifa(new TarifaPremium(10), 47_700);
    }

    private static void verificarTarifa(EstrategiaTarifa tarifa, int esperado) {
        DesgloseTarifa d = tarifa.calcular(53_000, 6_000);
        System.out.println("  " + tarifa.nombre() + ": envío $" + d.envio() + ", descuento $" + d.descuento()
                + ", total $" + d.total());
        comprobar("tarifa " + tarifa.nombre() + " = " + esperado, d.total() == esperado);
    }

    /** Builder + Decorator + Strategy + Chain + State inicial + Observer, todo en una sola petición. */
    private static Pedido escenarioPedidoExitoso(SaboresYaFachada fachada) {
        titulo("F2 - Pedido exitoso: 2 hamburguesas con queso y papas, moto, primer pedido, propina $2.000");
        Pedido pedido = fachada.crearPedido(new DatosPedido(1,
                List.of(new DatosItem(1, 2, List.of("QUESO", "PAPAS"))),
                "MOTO", "PRIMER_PEDIDO", null, 2_000, "Sin cebolla"));
        imprimir(pedido);
        // Cada hamburguesa: 18.000 + 2.500 + 6.000 = 26.500; x2 = 53.000; + envío 6.000 - 20% de 53.000 + propina 2.000
        comprobar("subtotal = 53.000", pedido.desglose().subtotal() == 53_000);
        comprobar("descuento primer pedido = 10.600", pedido.desglose().descuento() == 10_600);
        comprobar("total = 50.400", pedido.total() == 50_400);
        comprobar("estado inicial PENDIENTE", pedido.estado().nombre().equals("PENDIENTE"));
        comprobar("F3: se puede consultar el pedido", fachada.consultarPedido(pedido.id()) == pedido);
        esperarError("F3: pedido inexistente", NoEncontradoException.class, () -> fachada.consultarPedido(99));
        return pedido;
    }

    private static void escenarioErroresDeCreacion(SaboresYaFachada fachada) {
        titulo("Errores de validación al crear (cadena de responsabilidad)");
        List<DatosItem> hamburguesa = List.of(new DatosItem(1, 1, null));

        esperarError("restaurante cerrado (Sushi Noche a las 13:00)", ConflictoException.class,
                () -> crear(fachada, 3, List.of(new DatosItem(7, 2, null)), "MOTO", null));
        esperarError("plato agotado (Tiramisú)", ConflictoException.class,
                () -> crear(fachada, 2, List.of(new DatosItem(6, 2, null)), "MOTO", null));
        esperarError("monto mínimo no alcanzado ($18.000 < $20.000)", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, hamburguesa, "MOTO", null));
        esperarError("más de 15 platos (16)", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, List.of(new DatosItem(1, 16, null)), "MOTO", null));
        esperarError("licor sin edad", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, List.of(new DatosItem(3, 3, null)), "MOTO", null));
        esperarError("licor con edad 16", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, List.of(new DatosItem(3, 3, null)), "MOTO", 16));
        esperarError("plato de otro restaurante", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, List.of(new DatosItem(4, 2, null)), "MOTO", null));
        esperarError("bicicleta con 6 platos (máximo 5)", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, List.of(new DatosItem(1, 6, null)), "BICICLETA", null));
        esperarError("tipo de entrega desconocido (DRON)", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, hamburguesa, "DRON", null));
        esperarError("adición desconocida (CAVIAR)", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, List.of(new DatosItem(1, 2, List.of("CAVIAR"))), "MOTO", null));
        esperarError("restaurante inexistente", NoEncontradoException.class,
                () -> crear(fachada, 99, hamburguesa, "MOTO", null));
        esperarError("pedido sin platos", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, List.of(), "MOTO", null));
        esperarError("cantidad cero", SolicitudInvalidaException.class,
                () -> crear(fachada, 1, List.of(new DatosItem(1, 0, null)), "MOTO", null));
    }

    private static void escenarioEstados(SaboresYaFachada fachada, Pedido exitoso) {
        titulo("F4/F5 - State: transiciones permitidas y prohibidas");
        int id = exitoso.id();

        esperarError("pagar un pedido PENDIENTE (falta confirmar)", ConflictoException.class, () -> fachada.pagar(id));
        comprobar("confirmar: PENDIENTE -> CONFIRMADO", fachada.confirmar(id).estado().nombre().equals("CONFIRMADO"));
        esperarError("confirmar dos veces", ConflictoException.class, () -> fachada.confirmar(id));
        comprobar("pagar: CONFIRMADO -> PAGADO", fachada.pagar(id).estado().nombre().equals("PAGADO"));
        esperarError("cancelar un pedido PAGADO", ConflictoException.class, () -> fachada.cancelar(id));
        esperarError("pagar dos veces", ConflictoException.class, () -> fachada.pagar(id));
        comprobar("entregar: PAGADO -> ENTREGADO", fachada.entregar(id).estado().nombre().equals("ENTREGADO"));
        esperarError("confirmar un pedido ENTREGADO", ConflictoException.class, () -> fachada.confirmar(id));
        esperarError("pagar un pedido ENTREGADO", ConflictoException.class, () -> fachada.pagar(id));

        // Pedido con licor (cliente de 20 años) que se cancela.
        Pedido conLicor = crear(fachada, 1, List.of(new DatosItem(3, 3, null)), "RECOGER", 20);
        comprobar("licor con edad 20 se acepta", conLicor.estado().nombre().equals("PENDIENTE"));
        comprobar("cancelar: PENDIENTE -> CANCELADO", fachada.cancelar(conLicor.id()).estado().nombre().equals("CANCELADO"));
        esperarError("confirmar un pedido CANCELADO", ConflictoException.class, () -> fachada.confirmar(conLicor.id()));
        esperarError("pagar un pedido CANCELADO", ConflictoException.class, () -> fachada.pagar(conLicor.id()));
        esperarError("cancelar dos veces", ConflictoException.class, () -> fachada.cancelar(conLicor.id()));
    }

    private static void escenarioPago(SaboresYaFachada fachada) {
        titulo("F5 - Pago con la pasarela externa (Adapter)");

        // 15 churrascos = $480.000 + moto: supera el límite de la tarjeta de prueba ($400.000).
        Pedido grande = crear(fachada, 1, List.of(new DatosItem(2, 15, null)), "MOTO", null);
        System.out.println("  Pedido grande: total $" + grande.total());
        fachada.confirmar(grande.id());
        esperarError("pasarela rechaza el cobro (fondos insuficientes)", PagoRechazadoException.class,
                () -> fachada.pagar(grande.id()));
        comprobar("tras el rechazo el pedido sigue CONFIRMADO", grande.estado().nombre().equals("CONFIRMADO"));

        // Pedido pequeño, recoger en el local, cliente normal: se paga sin problema.
        Pedido pizzas = crear(fachada, 2, List.of(new DatosItem(4, 2, null)), "RECOGER", null);
        fachada.confirmar(pizzas.id());
        comprobar("pago aprobado: pizzas PAGADO", fachada.pagar(pizzas.id()).estado().nombre().equals("PAGADO"));
        comprobar("total de las pizzas = 48.000 (sin envío)", pizzas.total() == 48_000);
    }

    private static void escenarioResumenYReportes(SaboresYaFachada fachada, NotificadorRestaurante notificador,
                                                  CorreoSimulado correo) {
        titulo("F6 - Resumen (Observer) y reportes (Template Method)");
        ResumenVentas.Instantanea r = fachada.resumen();
        System.out.println("  " + r);
        // Creados: exitoso, con licor, grande, pizzas = 4. Cancelados: 1. Pagados: exitoso y pizzas.
        comprobar("pedidos creados = 4", r.pedidosCreados() == 4);
        comprobar("pedidos cancelados = 1", r.pedidosCancelados() == 1);
        comprobar("pedidos pagados = 2", r.pedidosPagados() == 2);
        comprobar("platos vendidos = 4", r.platosVendidos() == 4);
        comprobar("ingresos = 98.400", r.ingresos() == 98_400);

        imprimir(fachada.reporte("PLATOS"));
        imprimir(fachada.reporte("RESTAURANTES"));
        comprobar("reporte por plato tiene 2 filas", fachada.reporte("PLATOS").filas().size() == 2);
        comprobar("reporte por restaurante tiene 2 filas", fachada.reporte("RESTAURANTES").filas().size() == 2);
        esperarError("reporte desconocido", SolicitudInvalidaException.class, () -> fachada.reporte("INVENTARIO"));

        System.out.println("  Avisos al restaurante:");
        notificador.mensajes().forEach(m -> System.out.println("    " + m));
        System.out.println("  Correos al cliente:");
        correo.correos().forEach(m -> System.out.println("    " + m));
        comprobar("los observadores recibieron avisos", !notificador.mensajes().isEmpty() && !correo.correos().isEmpty());
    }

    // ---------------------------------------------------------------------
    // Utilidades de la prueba
    // ---------------------------------------------------------------------

    private static Pedido crear(SaboresYaFachada fachada, int restauranteId, List<DatosItem> items,
                                String entrega, Integer edad) {
        return fachada.crearPedido(new DatosPedido(restauranteId, items, entrega, "NORMAL", edad, null, null));
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("--- " + texto + " ---");
    }

    private static void imprimir(Pedido p) {
        System.out.println("  Pedido #" + p.id() + " [" + p.estado().nombre() + "] " + p.restaurante().nombre()
                + " | " + p.cantidadPlatos() + " platos | entrega " + p.entrega().nombre()
                + " (" + p.entrega().minutosEstimados() + " min) | tarifa " + p.tipoCliente());
        p.items().forEach(i -> System.out.println("     " + i.cantidad() + " x " + i.producto().descripcion()
                + " = $" + i.subtotal()));
        System.out.println("     subtotal $" + p.desglose().subtotal() + " + envío $" + p.desglose().envio()
                + " - descuento $" + p.desglose().descuento() + " + propina $" + p.propina()
                + " = TOTAL $" + p.total());
    }

    private static void imprimir(ReporteGenerado reporte) {
        System.out.println("  " + reporte.titulo() + ": " + reporte.encabezado());
        reporte.filas().forEach(f -> System.out.println("     " + f));
        reporte.totales().forEach(t -> System.out.println("     " + t));
    }

    private static void comprobar(String descripcion, boolean condicion) {
        comprobaciones++;
        if (!condicion) {
            fallos++;
        }
        System.out.println("  " + (condicion ? "OK    " : "FALLO ") + descripcion);
    }

    /** Verifica que la acción lance la excepción esperada e imprime el mensaje que vería el cliente. */
    private static void esperarError(String descripcion, Class<? extends RuntimeException> esperada, Runnable accion) {
        comprobaciones++;
        try {
            accion.run();
            fallos++;
            System.out.println("  FALLO " + descripcion + " (no lanzó " + esperada.getSimpleName() + ")");
        } catch (RuntimeException e) {
            boolean correcta = esperada.isInstance(e);
            if (!correcta) {
                fallos++;
            }
            System.out.println("  " + (correcta ? "OK    " : "FALLO ") + descripcion + " -> "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
