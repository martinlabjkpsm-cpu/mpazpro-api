package cl.mpaz.usuarios.excepcion;

import org.springframework.http.HttpStatus;

/** 401 - usuario o PIN incorrectos. */
public class NoAutorizadoException extends ApiException {
    public NoAutorizadoException(String mensaje) {
        super(HttpStatus.UNAUTHORIZED, mensaje);
    }
}
