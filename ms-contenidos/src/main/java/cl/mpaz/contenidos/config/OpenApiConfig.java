package cl.mpaz.contenidos.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/** Swagger UI en http://localhost:8080/swagger-ui.html */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "MPAZ PRO 3.º · ms-contenidos",
        version = "1.0.0",
        description = "Microservicio de contenidos (OA) y preguntas para la app Android MPAZ PRO 3.º (DSY1105)."))
public class OpenApiConfig {
}
