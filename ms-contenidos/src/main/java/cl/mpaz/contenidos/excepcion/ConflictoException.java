package cl.mpaz.contenidos.excepcion;

import org.springframework.http.HttpStatus;

/** 409 - la solicitud choca con una regla del negocio. */
public class ConflictoException extends ApiException {
    public ConflictoException(String mensaje) {
        super(HttpStatus.CONFLICT, mensaje);
    }
}
