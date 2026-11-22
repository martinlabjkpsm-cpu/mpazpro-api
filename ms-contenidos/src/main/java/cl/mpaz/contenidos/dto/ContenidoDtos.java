package cl.mpaz.contenidos.dto;

import cl.mpaz.contenidos.modelo.Contenido;
import cl.mpaz.contenidos.modelo.Estado;
import cl.mpaz.contenidos.modelo.Pregunta;
import cl.mpaz.contenidos.modelo.TipoActividad;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos que entran y salen de la API. Los nombres de los campos son los mismos de
 * ContenidoEntity y PreguntaEntity en la app, así Gson los convierte sin configuración extra.
 */
public final class ContenidoDtos {

    private ContenidoDtos() {
    }

    /** Se usa para crear (POST), editar (PUT) y responder. Al crear o editar, el id se ignora. */
    public record ContenidoDto(
            Integer id,
            @Schema(example = "Matemática") @NotBlank(message = "La asignatura es obligatoria") @Size(max = 60) String asignatura,
            @Schema(example = "Unidad 1: Números hasta 1 000") @Size(max = 120) String unidad,
            @Schema(example = "Números y operaciones") @Size(max = 120) String eje,
            @Schema(example = "MA03 OA 01") @NotBlank(message = "El código OA es obligatorio") @Size(max = 20) String codigoOa,
            @NotBlank(message = "El objetivo es obligatorio") @Size(max = 500) String objetivo,
            @NotBlank(message = "La explicación es obligatoria") @Size(max = 2000) String explicacion,
            @Size(max = 1000) String ejemplo,
            @Size(max = 255) String recursoReferencia,
            @Schema(example = "PENDIENTE") Estado estado,
            @Size(max = 500) String observacionUtp,
            Boolean asignado,
            @Schema(example = "3") @Min(value = 1, message = "Mínimo 1 intento") @Max(value = 5, message = "Máximo 5 intentos") Integer maxIntentos,
            Boolean informeValidado,
            @Size(max = 1000) String comentarioDocente,
            Long fechaValidacion,
            Integer intentosAlValidar) {

        public static ContenidoDto de(Contenido c) {
            return new ContenidoDto(c.getId(), c.getAsignatura(), c.getUnidad(), c.getEje(), c.getCodigoOa(),
                    c.getObjetivo(), c.getExplicacion(), c.getEjemplo(), c.getRecursoReferencia(), c.getEstado(),
                    c.getObservacionUtp(), c.isAsignado(), c.getMaxIntentos(), c.isInformeValidado(),
                    c.getComentarioDocente(), c.getFechaValidacion(), c.getIntentosAlValidar());
        }
    }

    /** Decisión de la UTP sobre un contenido. */
    public record RevisionRequest(
            @Schema(example = "APROBADO") @NotNull(message = "El estado es obligatorio") Estado estado,
            @Schema(example = "") @Size(max = 500) String observacionUtp) {
    }

    public record PreguntaDto(
            Integer id,
            Integer contenidoId,
            @Schema(example = "DESAFIO") @NotNull(message = "El tipo es obligatorio") TipoActividad tipo,
            @Schema(example = "¿Qué sigue? 130, 140, 150, ___") @NotBlank(message = "El enunciado es obligatorio") @Size(max = 300) String enunciado,
            @NotBlank(message = "La alternativa A es obligatoria") @Size(max = 150) String opcionA,
            @NotBlank(message = "La alternativa B es obligatoria") @Size(max = 150) String opcionB,
            @NotBlank(message = "La alternativa C es obligatoria") @Size(max = 150) String opcionC,
            @Schema(example = "1", description = "0 = A, 1 = B, 2 = C") @NotNull @Min(0) @Max(2) Integer correcta,
            @Schema(example = "1") @NotNull @Min(1) @Max(3) Integer dificultad,
            @NotBlank(message = "La retroalimentación es obligatoria") @Size(max = 300) String ayuda) {

        public static PreguntaDto de(Pregunta p) {
            return new PreguntaDto(p.getId(), p.getContenido().getId(), p.getTipo(), p.getEnunciado(),
                    p.getOpcionA(), p.getOpcionB(), p.getOpcionC(), p.getCorrecta(), p.getDificultad(), p.getAyuda());
        }
    }
}
