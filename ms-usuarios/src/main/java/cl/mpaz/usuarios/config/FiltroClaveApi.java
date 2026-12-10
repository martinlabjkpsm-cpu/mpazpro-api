package cl.mpaz.usuarios.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Protege /api/v1/usuarios/**: solo responde si la solicitud trae el encabezado X-Api-Key correcto.
 * Así la lista de usuarios no se ve desde el navegador. /auth (login, registro, recuperar),
 * /estado y Swagger quedan abiertos.
 */
@Component
public class FiltroClaveApi extends OncePerRequestFilter {

    private final byte[] clave;

    public FiltroClaveApi(@Value("${mpazpro.api-key:}") String clave) {
        this.clave = clave.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        return !req.getRequestURI().startsWith("/api/v1/usuarios");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String recibida = req.getHeader("X-Api-Key");
        boolean valida = clave.length > 0 && recibida != null
                && MessageDigest.isEqual(clave, recibida.getBytes(StandardCharsets.UTF_8));
        if (!valida) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"status\":401,\"mensaje\":\"Acceso no autorizado: falta la clave de la API\"}");
            return;
        }
        chain.doFilter(req, res);
    }
}