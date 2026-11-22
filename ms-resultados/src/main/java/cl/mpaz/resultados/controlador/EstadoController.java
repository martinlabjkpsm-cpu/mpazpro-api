package cl.mpaz.resultados.controlador;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Para comprobar antes de la defensa que el microservicio y la base responden. */
@RestController
@RequestMapping("/api/v1/estado")
@Tag(name = "Estado", description = "Salud del microservicio")
public class EstadoController {

    private final DataSource dataSource;

    public EstadoController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    @Operation(summary = "¿Está vivo?", description = "Responde el nombre del servicio y de la base conectada.")
    public Map<String, String> estado() throws Exception {
        Map<String, String> r = new LinkedHashMap<>();
        r.put("servicio", "ms-resultados");
        try (Connection c = dataSource.getConnection()) {
            r.put("baseDatos", c.getCatalog());
        }
        return r;
    }
}
