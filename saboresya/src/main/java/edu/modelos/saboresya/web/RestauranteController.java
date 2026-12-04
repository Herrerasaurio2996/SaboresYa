package edu.modelos.saboresya.web;

import edu.modelos.saboresya.dominio.fachada.SaboresYaFachada;
import edu.modelos.saboresya.web.dto.PlatoRespuesta;
import edu.modelos.saboresya.web.dto.RestauranteRespuesta;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** F1: restaurantes y su carta. Solo traduce HTTP a llamadas a la fachada. */
@RestController
@RequestMapping("/api/restaurantes")
public class RestauranteController {

    private final SaboresYaFachada fachada;

    public RestauranteController(SaboresYaFachada fachada) {
        this.fachada = fachada;
    }

    @GetMapping
    public List<RestauranteRespuesta> listar() {
        return fachada.listarRestaurantes().stream().map(RestauranteRespuesta::de).toList();
    }

    @GetMapping("/{id}/carta")
    public List<PlatoRespuesta> carta(@PathVariable int id) {
        return fachada.consultarRestaurante(id).carta().stream().map(PlatoRespuesta::de).toList();
    }
}
