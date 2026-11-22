package cl.mpaz.resultados.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/** Swagger UI en http://localhost:8081/swagger-ui.html */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "MPAZ PRO 3.º · ms-resultados",
        version = "1.0.0",
        description = "Microservicio de intentos y respuestas de los estudiantes para la app Android MPAZ PRO 3.º (DSY1105)."))
public class OpenApiConfig {
}
