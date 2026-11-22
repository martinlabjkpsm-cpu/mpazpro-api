package cl.mpaz.contenidos.controlador;

import cl.mpaz.contenidos.dto.ContenidoDtos.PreguntaDto;
import cl.mpaz.contenidos.servicio.ContenidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/preguntas")
@Tag(name = "Preguntas", description = "Preguntas de desafío y de prueba final")
public class PreguntaController {

    private final ContenidoService servicio;

    public PreguntaController(ContenidoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una pregunta")
    public PreguntaDto obtener(@PathVariable Integer id) {
        return servicio.obtenerPregunta(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar pregunta")
    public PreguntaDto actualizar(@PathVariable Integer id, @Valid @RequestBody PreguntaDto dto) {
        return servicio.actualizarPregunta(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar pregunta")
    public void eliminar(@PathVariable Integer id) {
        servicio.eliminarPregunta(id);
    }
}
