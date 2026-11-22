package cl.mpaz.resultados.dto;

import cl.mpaz.resultados.modelo.Intento;
import cl.mpaz.resultados.modelo.Respuesta;
import cl.mpaz.resultados.modelo.TipoActividad;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Mismos nombres de campo que IntentoEntity y RespuestaEntity en la app. */
public final class ResultadoDtos {

    private ResultadoDtos() {
    }

    public record RespuestaDto(
            Integer id,
            Integer intentoId,
            @Schema(example = "1") @NotNull(message = "La pregunta es obligatoria") Integer preguntaId,
            @Schema(example = "true") @NotNull Boolean esCorrecta,
            @Schema(example = "1", description = "0 = A, 1 = B, 2 = C, -1 = sin responder") @NotNull @Min(-1) @Max(2) Integer opcionElegida) {

        public static RespuestaDto de(Respuesta r) {
            return new RespuestaDto(r.getId(), r.getIntento().getId(), r.getPreguntaId(), r.isEsCorrecta(), r.getOpcionElegida());
        }
    }

    /** Lo que envía la app al terminar un desafío o la prueba. El servidor cuenta las correctas. */
    public record IntentoRequest(
            @Schema(example = "3") @NotNull(message = "El estudiante es obligatorio") Integer estudianteId,
            @Schema(example = "1") @NotNull(message = "El contenido es obligatorio") Integer contenidoId,
            @Schema(example = "PRUEBA") @NotNull(message = "El tipo es obligatorio") TipoActividad tipo,
            @Schema(description = "Opcional: milisegundos; si no llega, se usa la hora del servidor") Long fecha,
            @NotEmpty(message = "El intento debe tener al menos una respuesta") List<@Valid RespuestaDto> respuestas) {
    }

    public record IntentoDto(Integer id, Integer estudianteId, Integer contenidoId, TipoActividad tipo,
                             int correctas, int total, long fecha, List<RespuestaDto> respuestas) {

        public static IntentoDto de(Intento i) {
            return new IntentoDto(i.getId(), i.getEstudianteId(), i.getContenidoId(), i.getTipo(),
                    i.getCorrectas(), i.getTotal(), i.getFecha(),
                    i.getRespuestas().stream().map(RespuestaDto::de).toList());
        }
    }

    public record ConteoDto(long cantidad) {
    }
}
