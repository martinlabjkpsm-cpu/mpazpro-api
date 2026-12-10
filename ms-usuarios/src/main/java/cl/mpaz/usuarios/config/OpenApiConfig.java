package cl.mpaz.usuarios.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/** Swagger UI en http://localhost:8082/swagger-ui.html */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "MPAZ PRO 3.º · ms-usuarios",
        version = "1.0.0",
        description = "Usuarios y roles de la app Android MPAZ PRO 3.º (DSY1105): login, registro, recuperación de PIN, perfil y CRUD del administrador."))
public class OpenApiConfig {
}
