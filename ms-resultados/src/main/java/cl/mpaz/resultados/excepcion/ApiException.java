package cl.mpaz.resultados.excepcion;

import org.springframework.http.HttpStatus;

/** Error del negocio con su estado HTTP (mismo patrón que la API de Gotita). */
public class ApiException extends RuntimeException {

    private final HttpStatus estado;

    public ApiException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
