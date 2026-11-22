package cl.mpaz.contenidos.controlador;

import cl.mpaz.contenidos.dto.ContenidoDtos.ContenidoDto;
import cl.mpaz.contenidos.dto.ContenidoDtos.PreguntaDto;
import cl.mpaz.contenidos.dto.ContenidoDtos.RevisionRequest;
import cl.mpaz.contenidos.modelo.TipoActividad;
import cl.mpaz.contenidos.servicio.ContenidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** CRUD de contenidos (docente) y revisión (UTP). */
@RestController
@RequestMapping("/api/v1/contenidos")
@Tag(name = "Contenidos", description = "Objetivos de aprendizaje con su material")
public class ContenidoController {

    private final ContenidoService servicio;

    public ContenidoController(ContenidoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar contenidos", description = "Filtro opcional ?asignatura=Matemática")
    public List<ContenidoDto> listar(@RequestParam(required = false) String asignatura) {
        return servicio.listar(asignatura);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un contenido", description = "404 si no existe.")
    public ContenidoDto obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear contenido", description = "Docente. Queda PENDIENTE de revisión. 409 si la asignatura ya tiene otra unidad.")
    public ContenidoDto crear(@Valid @RequestBody ContenidoDto dto) {
        return servicio.crear(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar contenido", description = "Reemplaza todos los campos (también asignar, intentos y validación del informe).")
    public ContenidoDto actualizar(@PathVariable Integer id, @Valid @RequestBody ContenidoDto dto) {
        return servicio.actualizar(id, dto);
    }

    @PatchMapping("/{id}/revision")
    @Operation(summary = "Revisión UTP", description = "APROBADO (409 sin desafíos o sin prueba) o RECHAZADO (exige observación).")
    public ContenidoDto revisar(@PathVariable Integer id, @Valid @RequestBody RevisionRequest req) {
        return servicio.revisar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar contenido", description = "Borra también sus preguntas.")
    public void eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
    }

    @GetMapping("/{id}/preguntas")
    @Operation(summary = "Preguntas de un contenido", description = "Filtro opcional ?tipo=DESAFIO o ?tipo=PRUEBA")
    public List<PreguntaDto> preguntas(@PathVariable Integer id, @RequestParam(required = false) TipoActividad tipo) {
        return servicio.preguntasDe(id, tipo);
    }

    @PostMapping("/{id}/preguntas")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar pregunta", description = "Desafío o prueba final con tres alternativas.")
    public PreguntaDto agregarPregunta(@PathVariable Integer id, @Valid @RequestBody PreguntaDto dto) {
        return servicio.agregarPregunta(id, dto);
    }
}
