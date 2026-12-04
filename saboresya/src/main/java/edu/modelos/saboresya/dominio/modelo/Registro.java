package edu.modelos.saboresya.dominio.modelo;

import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Catálogo de elementos intercambiables identificados por nombre (tipos de entrega, tarifas,
 * adiciones, reportes). Reemplaza al típico if/else o switch por nombre: agregar una variante
 * nueva es una línea de configuración, sin tocar la lógica existente. No es un patrón del
 * banco; es solo un mapa con un mensaje de error claro.
 */
public class Registro<T> {

    private final String categoria;
    private final Map<String, T> elementos = new LinkedHashMap<>();

    public Registro(String categoria) {
        this.categoria = categoria;
    }

    public Registro<T> registrar(String nombre, T elemento) {
        elementos.put(clave(nombre), elemento);
        return this;
    }

    public T obtener(String nombre) {
        T elemento = nombre == null ? null : elementos.get(clave(nombre));
        if (elemento == null) {
            throw new SolicitudInvalidaException(
                    "Valor no soportado para '" + categoria + "': '" + nombre + "'. Opciones: " + elementos.keySet());
        }
        return elemento;
    }

    private static String clave(String nombre) {
        return nombre.trim().toUpperCase(Locale.ROOT);
    }
}
