package edu.modelos.saboresya.dominio.modelo;

import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;

import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Negocio con su carta, su horario de atención (apertura inclusive, cierre exclusivo) y su nombre. */
public class Restaurante {

    private final int id;
    private final String nombre;
    private final LocalTime apertura;
    private final LocalTime cierre;
    private final Map<Integer, Plato> carta = new LinkedHashMap<>();

    public Restaurante(int id, String nombre, LocalTime apertura, LocalTime cierre, List<Plato> platos) {
        this.id = id;
        this.nombre = nombre;
        this.apertura = apertura;
        this.cierre = cierre;
        platos.forEach(plato -> carta.put(plato.id(), plato));
    }

    public boolean estaAbierto(LocalTime hora) {
        return !hora.isBefore(apertura) && hora.isBefore(cierre);
    }

    /** Busca un plato en la carta; si no pertenece a este restaurante, la solicitud es inválida. */
    public Plato obtenerPlato(int platoId) {
        Plato plato = carta.get(platoId);
        if (plato == null) {
            throw new SolicitudInvalidaException(
                    "El plato " + platoId + " no está en la carta de " + nombre);
        }
        return plato;
    }

    public List<Plato> carta() {
        return List.copyOf(carta.values());
    }

    public int id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }

    public LocalTime apertura() {
        return apertura;
    }

    public LocalTime cierre() {
        return cierre;
    }
}
