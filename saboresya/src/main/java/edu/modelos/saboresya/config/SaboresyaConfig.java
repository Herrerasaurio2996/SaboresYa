package edu.modelos.saboresya.config;

import edu.modelos.saboresya.dominio.adicion.BebidaAdicional;
import edu.modelos.saboresya.dominio.adicion.PorcionPapas;
import edu.modelos.saboresya.dominio.adicion.ProductoPedido;
import edu.modelos.saboresya.dominio.adicion.QuesoExtra;
import edu.modelos.saboresya.dominio.adicion.SalsaExtra;
import edu.modelos.saboresya.dominio.entrega.EntregaBicicleta;
import edu.modelos.saboresya.dominio.entrega.EntregaLocal;
import edu.modelos.saboresya.dominio.entrega.EntregaMoto;
import edu.modelos.saboresya.dominio.entrega.TipoEntrega;
import edu.modelos.saboresya.dominio.fachada.ArmadorItems;
import edu.modelos.saboresya.dominio.fachada.Catalogos;
import edu.modelos.saboresya.dominio.fachada.SaboresYaFachada;
import edu.modelos.saboresya.dominio.modelo.Plato;
import edu.modelos.saboresya.dominio.modelo.Registro;
import edu.modelos.saboresya.dominio.modelo.Restaurante;
import edu.modelos.saboresya.dominio.observador.CorreoSimulado;
import edu.modelos.saboresya.dominio.observador.NotificadorRestaurante;
import edu.modelos.saboresya.dominio.observador.ResumenVentas;
import edu.modelos.saboresya.dominio.pago.AdaptadorPasarelaExterna;
import edu.modelos.saboresya.dominio.pago.PasarelaExterna;
import edu.modelos.saboresya.dominio.pago.ProcesadorPago;
import edu.modelos.saboresya.dominio.parametros.ParametrosApp;
import edu.modelos.saboresya.dominio.reporte.ReporteBase;
import edu.modelos.saboresya.dominio.reporte.ReporteVentasPorPlato;
import edu.modelos.saboresya.dominio.reporte.ReporteVentasPorRestaurante;
import edu.modelos.saboresya.dominio.tarifa.EstrategiaTarifa;
import edu.modelos.saboresya.dominio.tarifa.TarifaEnvioGratis;
import edu.modelos.saboresya.dominio.tarifa.TarifaNormal;
import edu.modelos.saboresya.dominio.tarifa.TarifaPremium;
import edu.modelos.saboresya.dominio.tarifa.TarifaPrimerPedido;
import edu.modelos.saboresya.dominio.validacion.ValidadorDisponibilidad;
import edu.modelos.saboresya.dominio.validacion.ValidadorEdad;
import edu.modelos.saboresya.dominio.validacion.ValidadorEntrega;
import edu.modelos.saboresya.dominio.validacion.ValidadorMaximoPlatos;
import edu.modelos.saboresya.dominio.validacion.ValidadorMontoMinimo;
import edu.modelos.saboresya.dominio.validacion.ValidadorPedido;
import edu.modelos.saboresya.dominio.validacion.ValidadorRestauranteAbierto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Ensamblaje: crea los objetos del dominio, los conecta y carga los datos de ejemplo. Aquí vive
 * toda la configuración (qué tarifas, entregas, adiciones, reglas y observadores existen);
 * agregar una variante nueva es una línea en este archivo. Los métodos públicos son Java
 * normal, por eso {@link AppConsola} puede usarlos sin arrancar Spring.
 */
@Configuration
public class SaboresyaConfig {

    @Bean
    public Clock reloj() {
        return Clock.system(ZoneId.of("America/Bogota"));
    }

    @Bean
    public ParametrosApp parametros() {
        return ParametrosApp.getInstance();
    }

    /** Pasarela de pago de terceros (simulada). */
    @Bean
    public PasarelaExterna pasarelaExterna() {
        return new PasarelaExterna();
    }

    /** El dominio solo conoce {@link ProcesadorPago}; el adaptador traduce hacia la pasarela. */
    @Bean
    public ProcesadorPago procesadorPago(PasarelaExterna pasarelaExterna) {
        return new AdaptadorPasarelaExterna(pasarelaExterna);
    }

    /** Cadena de validación: el orden de los eslabones es el orden de las reglas. */
    @Bean
    public ValidadorPedido validaciones(ParametrosApp parametros) {
        ValidadorPedido cadena = new ValidadorRestauranteAbierto();
        cadena.enlazar(new ValidadorDisponibilidad())
                .enlazar(new ValidadorMaximoPlatos(parametros.maxPlatos()))
                .enlazar(new ValidadorMontoMinimo(parametros.montoMinimo()))
                .enlazar(new ValidadorEdad(parametros.edadMinima()))
                .enlazar(new ValidadorEntrega());
        return cadena;
    }

    @Bean
    public Catalogos catalogos() {
        Registro<TipoEntrega> entregas = new Registro<TipoEntrega>("Tipo de entrega")
                .registrar("MOTO", new EntregaMoto())
                .registrar("BICICLETA", new EntregaBicicleta())
                .registrar("RECOGER", new EntregaLocal());

        Registro<EstrategiaTarifa> tarifas = new Registro<EstrategiaTarifa>("Tipo de cliente")
                .registrar("NORMAL", new TarifaNormal())
                .registrar("ENVIO_GRATIS", new TarifaEnvioGratis(50_000))
                .registrar("PRIMER_PEDIDO", new TarifaPrimerPedido(20))
                .registrar("PREMIUM", new TarifaPremium(10));

        Registro<ReporteBase> reportes = new Registro<ReporteBase>("Reporte")
                .registrar("PLATOS", new ReporteVentasPorPlato())
                .registrar("RESTAURANTES", new ReporteVentasPorRestaurante());

        return new Catalogos(entregas, tarifas, reportes);
    }

    @Bean
    public ArmadorItems armadorItems() {
        Registro<UnaryOperator<ProductoPedido>> adiciones = new Registro<UnaryOperator<ProductoPedido>>("Adición")
                .registrar("QUESO", QuesoExtra::new)
                .registrar("PAPAS", PorcionPapas::new)
                .registrar("SALSA", SalsaExtra::new)
                .registrar("BEBIDA", BebidaAdicional::new);
        return new ArmadorItems(adiciones);
    }

    // ---- observadores ----

    @Bean
    public ResumenVentas resumenVentas() {
        return new ResumenVentas();
    }

    @Bean
    public NotificadorRestaurante notificadorRestaurante() {
        return new NotificadorRestaurante();
    }

    @Bean
    public CorreoSimulado correoSimulado() {
        return new CorreoSimulado();
    }

    /**
     * La fachada recibe todo ya construido. El resumen queda suscrito dentro de la fachada;
     * el notificador y el correo se suscriben aquí.
     */
    @Bean
    public SaboresYaFachada fachada(Catalogos catalogos, ArmadorItems armador, ValidadorPedido validaciones,
                                    ProcesadorPago procesadorPago, ResumenVentas resumen,
                                    NotificadorRestaurante notificador, CorreoSimulado correo,
                                    ParametrosApp parametros, Clock reloj) {
        SaboresYaFachada fachada = new SaboresYaFachada(restaurantesDeEjemplo(), catalogos, armador,
                validaciones, procesadorPago, resumen, parametros::siguienteIdPedido, reloj);
        fachada.suscribir(notificador);
        fachada.suscribir(correo);
        return fachada;
    }

    // ---- datos de ejemplo (en memoria) ----

    private List<Restaurante> restaurantesDeEjemplo() {
        return List.of(
                new Restaurante(1, "Parrilla Don Pepe", LocalTime.of(8, 0), LocalTime.of(22, 0), List.of(
                        new Plato(1, "Hamburguesa Clásica", 18_000, false, true),
                        new Plato(2, "Churrasco", 32_000, false, true),
                        new Plato(3, "Cerveza Artesanal", 9_000, true, true))),
                new Restaurante(2, "Pizzería Napoli", LocalTime.of(11, 0), LocalTime.of(23, 0), List.of(
                        new Plato(4, "Pizza Margarita", 24_000, false, true),
                        new Plato(5, "Lasaña", 28_000, false, true),
                        new Plato(6, "Tiramisú", 12_000, false, false))),
                new Restaurante(3, "Sushi Noche", LocalTime.of(18, 0), LocalTime.of(23, 0), List.of(
                        new Plato(7, "Roll California", 26_000, false, true),
                        new Plato(8, "Gyozas", 15_000, false, true),
                        new Plato(9, "Té helado", 6_000, false, true))));
    }
}
