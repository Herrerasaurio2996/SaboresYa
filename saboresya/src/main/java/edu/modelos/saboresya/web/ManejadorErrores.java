package edu.modelos.saboresya.web;

import edu.modelos.saboresya.dominio.excepcion.ConflictoException;
import edu.modelos.saboresya.dominio.excepcion.NoEncontradoException;
import edu.modelos.saboresya.dominio.excepcion.PagoRechazadoException;
import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;
import edu.modelos.saboresya.web.dto.ErrorRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Traduce toda excepción a un código HTTP y al JSON {"error": "..."}. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler({SolicitudInvalidaException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorRespuesta> solicitudInvalida(Exception e) {
        // Los errores técnicos de lectura (JSON roto, id no numérico) se resumen sin detalles internos.
        boolean delDominio = e instanceof SolicitudInvalidaException;
        return responder(HttpStatus.BAD_REQUEST,
                delDominio ? e.getMessage() : "Petición mal formada: revise el cuerpo JSON y los parámetros de la ruta");
    }

    @ExceptionHandler({NoEncontradoException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorRespuesta> noEncontrado(Exception e) {
        boolean delDominio = e instanceof NoEncontradoException;
        return responder(HttpStatus.NOT_FOUND, delDominio ? e.getMessage() : "La ruta solicitada no existe");
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorRespuesta> conflicto(ConflictoException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(PagoRechazadoException.class)
    public ResponseEntity<ErrorRespuesta> pagoRechazado(PagoRechazadoException e) {
        return responder(HttpStatus.PAYMENT_REQUIRED, e.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorRespuesta> metodoNoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP no permitido en esta ruta");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorRespuesta> tipoNoSoportado(HttpMediaTypeNotSupportedException e) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El cuerpo debe enviarse como application/json");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespuesta> inesperado(Exception e) {
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private ResponseEntity<ErrorRespuesta> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorRespuesta(mensaje));
    }
}
