package edu.modelos.saboresya.dominio.validacion;

/**
 * PATRÓN CHAIN OF RESPONSIBILITY (P10). Cada eslabón comprueba UNA regla y pasa la solicitud al
 * siguiente; el primero que la incumple lanza la excepción y corta la cadena. Las reglas pueden
 * añadirse, quitarse o reordenarse al armar la cadena (en la configuración), sin tocar a la
 * fachada. Sin el patrón, crear un pedido sería un método largo con todas las reglas mezcladas.
 */
public abstract class ValidadorPedido {

    private ValidadorPedido siguiente;

    /** Enlaza el siguiente eslabón y lo devuelve, para poder encadenar llamadas. */
    public ValidadorPedido enlazar(ValidadorPedido siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    /** Aplica la regla de este eslabón y continúa con el siguiente, si lo hay. */
    public final void validar(SolicitudPedido solicitud) {
        comprobar(solicitud);
        if (siguiente != null) {
            siguiente.validar(solicitud);
        }
    }

    /** Regla propia del eslabón: lanza una excepción si no se cumple. */
    protected abstract void comprobar(SolicitudPedido solicitud);
}
