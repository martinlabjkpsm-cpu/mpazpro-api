package cl.mpaz.contenidos.servicio;

import cl.mpaz.contenidos.dto.ContenidoDtos.ContenidoDto;
import cl.mpaz.contenidos.dto.ContenidoDtos.PreguntaDto;
import cl.mpaz.contenidos.dto.ContenidoDtos.RevisionRequest;
import cl.mpaz.contenidos.excepcion.ApiException;
import cl.mpaz.contenidos.excepcion.ConflictoException;
import cl.mpaz.contenidos.excepcion.NoEncontradoException;
import cl.mpaz.contenidos.modelo.Contenido;
import cl.mpaz.contenidos.modelo.Estado;
import cl.mpaz.contenidos.modelo.Pregunta;
import cl.mpaz.contenidos.modelo.TipoActividad;
import cl.mpaz.contenidos.repositorio.ContenidoRepository;
import cl.mpaz.contenidos.repositorio.PreguntaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas del negocio (las mismas que valida la app):
 * - una sola unidad por asignatura;
 * - la UTP no aprueba un contenido sin desafíos o sin prueba final;
 * - para rechazar, la UTP debe escribir una observación.
 */
@Service
public class ContenidoService {

    private final ContenidoRepository contenidos;
    private final PreguntaRepository preguntas;

    public ContenidoService(ContenidoRepository contenidos, PreguntaRepository preguntas) {
        this.contenidos = contenidos;
        this.preguntas = preguntas;
    }

    // ---------- Contenidos ----------

    @Transactional(readOnly = true)
    public List<ContenidoDto> listar(String asignatura) {
        List<Contenido> lista = (asignatura == null || asignatura.isBlank())
                ? contenidos.findAllByOrderByAsignaturaAscIdAsc()
                : contenidos.findByAsignaturaIgnoreCase(asignatura.trim());
        return lista.stream().map(ContenidoDto::de).toList();
    }

    @Transactional(readOnly = true)
    public ContenidoDto obtener(Integer id) {
        return ContenidoDto.de(buscar(id));
    }

    @Transactional
    public ContenidoDto crear(ContenidoDto dto) {
        validarUnaUnidadPorAsignatura(null, dto);
        Contenido c = new Contenido();
        copiar(dto, c);
        return ContenidoDto.de(contenidos.save(c));
    }

    @Transactional
    public ContenidoDto actualizar(Integer id, ContenidoDto dto) {
        Contenido c = buscar(id);
        validarUnaUnidadPorAsignatura(id, dto);
        copiar(dto, c);
        return ContenidoDto.de(c);
    }

    /** La UTP aprueba o rechaza. */
    @Transactional
    public ContenidoDto revisar(Integer id, RevisionRequest req) {
        Contenido c = buscar(id);
        String observacion = req.observacionUtp() == null ? "" : req.observacionUtp().trim();
        switch (req.estado()) {
            case APROBADO -> {
                if (preguntas.countByContenidoIdAndTipo(id, TipoActividad.DESAFIO) == 0
                        || preguntas.countByContenidoIdAndTipo(id, TipoActividad.PRUEBA) == 0) {
                    throw new ConflictoException("No se puede aprobar: el contenido necesita al menos un desafío y una pregunta de prueba final");
                }
            }
            case RECHAZADO -> {
                if (observacion.isEmpty()) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "Para rechazar se debe escribir una observación");
                }
            }
            case PENDIENTE -> throw new ApiException(HttpStatus.BAD_REQUEST, "La revisión debe ser APROBADO o RECHAZADO");
        }
        c.setEstado(req.estado());
        c.setObservacionUtp(observacion);
        if (req.estado() == Estado.RECHAZADO) {
            c.setAsignado(false);
        }
        return ContenidoDto.de(c);
    }

    /** Borra el contenido y sus preguntas. */
    @Transactional
    public void eliminar(Integer id) {
        contenidos.delete(buscar(id));
    }

    // ---------- Preguntas ----------

    @Transactional(readOnly = true)
    public List<PreguntaDto> preguntasDe(Integer contenidoId, TipoActividad tipo) {
        buscar(contenidoId);
        List<Pregunta> lista = (tipo == null)
                ? preguntas.findByContenidoIdOrderByTipoAscDificultadAsc(contenidoId)
                : preguntas.findByContenidoIdAndTipoOrderByDificultadAsc(contenidoId, tipo);
        return lista.stream().map(PreguntaDto::de).toList();
    }

    @Transactional(readOnly = true)
    public PreguntaDto obtenerPregunta(Integer id) {
        return PreguntaDto.de(buscarPregunta(id));
    }

    @Transactional
    public PreguntaDto agregarPregunta(Integer contenidoId, PreguntaDto dto) {
        Contenido c = buscar(contenidoId);
        Pregunta p = new Pregunta();
        copiar(dto, p);
        c.agregarPregunta(p);
        return PreguntaDto.de(preguntas.save(p));
    }

    @Transactional
    public PreguntaDto actualizarPregunta(Integer id, PreguntaDto dto) {
        Pregunta p = buscarPregunta(id);
        copiar(dto, p);
        return PreguntaDto.de(p);
    }

    @Transactional
    public void eliminarPregunta(Integer id) {
        Pregunta p = buscarPregunta(id);
        p.getContenido().getPreguntas().remove(p);
        preguntas.delete(p);
    }

    // ---------- Apoyo ----------

    private Contenido buscar(Integer id) {
        return contenidos.findById(id).orElseThrow(() -> new NoEncontradoException("No existe el contenido " + id));
    }

    private Pregunta buscarPregunta(Integer id) {
        return preguntas.findById(id).orElseThrow(() -> new NoEncontradoException("No existe la pregunta " + id));
    }

    /** 409 si la asignatura ya tiene contenidos de otra unidad. */
    private void validarUnaUnidadPorAsignatura(Integer idActual, ContenidoDto dto) {
        String unidad = texto(dto.unidad());
        contenidos.findByAsignaturaIgnoreCase(dto.asignatura().trim()).stream()
                .filter(otro -> !otro.getId().equals(idActual))
                .filter(otro -> !otro.getUnidad().trim().equalsIgnoreCase(unidad))
                .findFirst()
                .ifPresent(otro -> {
                    throw new ConflictoException("La asignatura " + otro.getAsignatura()
                            + " ya trabaja la unidad \"" + otro.getUnidad() + "\": solo se permite una unidad por asignatura");
                });
    }

    private static void copiar(ContenidoDto d, Contenido c) {
        c.setAsignatura(d.asignatura().trim());
        c.setUnidad(texto(d.unidad()));
        c.setEje(texto(d.eje()));
        c.setCodigoOa(d.codigoOa().trim());
        c.setObjetivo(d.objetivo().trim());
        c.setExplicacion(d.explicacion().trim());
        c.setEjemplo(texto(d.ejemplo()));
        c.setRecursoReferencia(texto(d.recursoReferencia()));
        c.setEstado(d.estado() == null ? Estado.PENDIENTE : d.estado());
        c.setObservacionUtp(texto(d.observacionUtp()));
        c.setAsignado(Boolean.TRUE.equals(d.asignado()));
        c.setMaxIntentos(d.maxIntentos() == null ? 3 : d.maxIntentos());
        c.setInformeValidado(Boolean.TRUE.equals(d.informeValidado()));
        c.setComentarioDocente(texto(d.comentarioDocente()));
        c.setFechaValidacion(d.fechaValidacion());
        c.setIntentosAlValidar(d.intentosAlValidar() == null ? 0 : d.intentosAlValidar());
    }

    private static void copiar(PreguntaDto d, Pregunta p) {
        p.setTipo(d.tipo());
        p.setEnunciado(d.enunciado().trim());
        p.setOpcionA(d.opcionA().trim());
        p.setOpcionB(d.opcionB().trim());
        p.setOpcionC(d.opcionC().trim());
        p.setCorrecta(d.correcta());
        p.setDificultad(d.dificultad());
        p.setAyuda(d.ayuda().trim());
    }

    private static String texto(String s) {
        return s == null ? "" : s.trim();
    }
}
