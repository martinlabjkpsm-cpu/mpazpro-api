package cl.mpaz.resultados.servicio;

import cl.mpaz.resultados.dto.ResultadoDtos.ConteoDto;
import cl.mpaz.resultados.dto.ResultadoDtos.IntentoDto;
import cl.mpaz.resultados.dto.ResultadoDtos.IntentoRequest;
import cl.mpaz.resultados.dto.ResultadoDtos.RespuestaDto;
import cl.mpaz.resultados.excepcion.NoEncontradoException;
import cl.mpaz.resultados.modelo.Intento;
import cl.mpaz.resultados.modelo.Respuesta;
import cl.mpaz.resultados.modelo.TipoActividad;
import cl.mpaz.resultados.repositorio.IntentoRepository;
import cl.mpaz.resultados.repositorio.RespuestaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Guarda y consulta intentos. Las correctas y el total los calcula el servidor a partir de las respuestas. */
@Service
public class ResultadoService {

    private final IntentoRepository intentos;
    private final RespuestaRepository respuestas;

    public ResultadoService(IntentoRepository intentos, RespuestaRepository respuestas) {
        this.intentos = intentos;
        this.respuestas = respuestas;
    }

    @Transactional
    public IntentoDto registrar(IntentoRequest req) {
        Intento i = new Intento();
        i.setEstudianteId(req.estudianteId());
        i.setContenidoId(req.contenidoId());
        i.setTipo(req.tipo());
        i.setFecha(req.fecha() == null ? System.currentTimeMillis() : req.fecha());
        req.respuestas().forEach(r -> i.agregarRespuesta(new Respuesta(r.preguntaId(), r.esCorrecta(), r.opcionElegida())));
        i.setTotal(req.respuestas().size());
        i.setCorrectas((int) req.respuestas().stream().filter(RespuestaDto::esCorrecta).count());
        return IntentoDto.de(intentos.save(i));
    }

    @Transactional(readOnly = true)
    public List<IntentoDto> listar(Integer estudianteId, Integer contenidoId, TipoActividad tipo) {
        return intentos.buscar(estudianteId, contenidoId, tipo).stream().map(IntentoDto::de).toList();
    }

    @Transactional(readOnly = true)
    public IntentoDto obtener(Integer id) {
        return IntentoDto.de(buscar(id));
    }

    /** Cuántas veces un estudiante rindió un tipo de actividad en un contenido. */
    @Transactional(readOnly = true)
    public ConteoDto contar(Integer estudianteId, Integer contenidoId, TipoActividad tipo) {
        return new ConteoDto(intentos.countByEstudianteIdAndContenidoIdAndTipo(estudianteId, contenidoId, tipo));
    }

    @Transactional(readOnly = true)
    public List<RespuestaDto> respuestasDe(List<Integer> intentoIds) {
        return respuestas.findByIntentoIdInOrderByIdAsc(intentoIds).stream().map(RespuestaDto::de).toList();
    }

    @Transactional
    public void eliminar(Integer id) {
        intentos.delete(buscar(id));
    }

    private Intento buscar(Integer id) {
        return intentos.findById(id).orElseThrow(() -> new NoEncontradoException("No existe el intento " + id));
    }
}
