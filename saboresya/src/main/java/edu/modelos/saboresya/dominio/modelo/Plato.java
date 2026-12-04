package edu.modelos.saboresya.dominio.modelo;

/** Producto de la carta de un restaurante. Los precios son enteros en pesos. */
public record Plato(int id, String nombre, int precioBase, boolean restringido, boolean disponible) {
}
