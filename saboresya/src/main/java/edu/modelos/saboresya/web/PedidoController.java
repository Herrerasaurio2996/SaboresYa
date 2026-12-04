package edu.modelos.saboresya.web;

import edu.modelos.saboresya.dominio.fachada.SaboresYaFachada;
import edu.modelos.saboresya.web.dto.PedidoPeticion;
import edu.modelos.saboresya.web.dto.PedidoRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** F2 a F5: crear, consultar, confirmar, cancelar y pagar pedidos. Sin lógica de negocio. */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final SaboresYaFachada fachada;

    public PedidoController(SaboresYaFachada fachada) {
        this.fachada = fachada;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoRespuesta crear(@RequestBody PedidoPeticion peticion) {
        return PedidoRespuesta.de(fachada.crearPedido(peticion.aDominio()));
    }

    @GetMapping("/{id}")
    public PedidoRespuesta consultar(@PathVariable int id) {
        return PedidoRespuesta.de(fachada.consultarPedido(id));
    }

    @PostMapping("/{id}/confirmar")
    public PedidoRespuesta confirmar(@PathVariable int id) {
        return PedidoRespuesta.de(fachada.confirmar(id));
    }

    @PostMapping("/{id}/cancelar")
    public PedidoRespuesta cancelar(@PathVariable int id) {
        return PedidoRespuesta.de(fachada.cancelar(id));
    }

    @PostMapping("/{id}/pago")
    public PedidoRespuesta pagar(@PathVariable int id) {
        return PedidoRespuesta.de(fachada.pagar(id));
    }
}
