package cl.mpaz.resultados.controlador;

import cl.mpaz.resultados.dto.ResultadoDtos.ConteoDto;
import cl.mpaz.resultados.dto.ResultadoDtos.IntentoDto;
import cl.mpaz.resultados.dto.ResultadoDtos.IntentoRequest;
import cl.mpaz.resultados.dto.ResultadoDtos.RespuestaDto;
import cl.mpaz.resultados.modelo.TipoActividad;
import cl.mpaz.resultados.servicio.ResultadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Intentos", description = "Desafíos y pruebas finales rendidos por los estudiantes")
public class IntentoController {

    private final ResultadoService servicio;

    public IntentoController(ResultadoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/intentos")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar intento", description = "Estudiante. Guarda el intento con sus respuestas y calcula las correctas.")
    public IntentoDto registrar(@Valid @RequestBody IntentoRequest req) {
        return servicio.registrar(req);
    }

    @GetMapping("/intentos")
    @Operation(summary = "Listar intentos", description = "Filtros opcionales: ?estudianteId=3&contenidoId=1&tipo=PRUEBA")
    public List<IntentoDto> listar(@RequestParam(required = false) Integer estudianteId,
                                   @RequestParam(required = false) Integer contenidoId,
                                   @RequestParam(required = false) TipoActividad tipo) {
        return servicio.listar(estudianteId, contenidoId, tipo);
    }

    @GetMapping("/intentos/contar")
    @Operation(summary = "Contar intentos", description = "Cuántas veces el estudiante rindió la actividad (para limitar los intentos de la prueba).")
    public ConteoDto contar(@RequestParam Integer estudianteId, @RequestParam Integer contenidoId,
                            @RequestParam(defaultValue = "PRUEBA") TipoActividad tipo) {
        return servicio.contar(estudianteId, contenidoId, tipo);
    }

    @GetMapping("/intentos/{id}")
    @Operation(summary = "Detalle de un intento", description = "Incluye sus respuestas. 404 si no existe.")
    public IntentoDto obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @DeleteMapping("/intentos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar intento", description = "Borra también sus respuestas.")
    public void eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
    }

    @GetMapping("/respuestas")
    @Operation(summary = "Respuestas de varios intentos", description = "Para el informe del docente: ?intentoIds=1,2,3")
    public List<RespuestaDto> respuestas(@RequestParam List<Integer> intentoIds) {
        return servicio.respuestasDe(intentoIds);
    }
}
