package cl.mpaz.contenidos.servicio;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cl.mpaz.contenidos.dto.ContenidoDtos.ContenidoDto;
import cl.mpaz.contenidos.dto.ContenidoDtos.RevisionRequest;
import cl.mpaz.contenidos.excepcion.ApiException;
import cl.mpaz.contenidos.excepcion.ConflictoException;
import cl.mpaz.contenidos.excepcion.NoEncontradoException;
import cl.mpaz.contenidos.modelo.Contenido;
import cl.mpaz.contenidos.modelo.Estado;
import cl.mpaz.contenidos.modelo.TipoActividad;
import cl.mpaz.contenidos.repositorio.ContenidoRepository;
import cl.mpaz.contenidos.repositorio.PreguntaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Reglas del negocio sin base de datos: los repositorios son mocks de Mockito. */
class ContenidoServiceTest {

    private ContenidoRepository contenidos;
    private PreguntaRepository preguntas;
    private ContenidoService servicio;

    @BeforeEach
    void preparar() {
        contenidos = mock(ContenidoRepository.class);
        preguntas = mock(PreguntaRepository.class);
        servicio = new ContenidoService(contenidos, preguntas);
    }

    private static ContenidoDto dto(String asignatura, String unidad) {
        return new ContenidoDto(null, asignatura, unidad, "Eje", "MA03 OA 02", "Objetivo", "Explicación",
                "", "", null, "", false, 3, false, "", null, 0);
    }

    private static Contenido existente(String asignatura, String unidad) {
        Contenido c = mock(Contenido.class);
        when(c.getId()).thenReturn(99);
        when(c.getAsignatura()).thenReturn(asignatura);
        when(c.getUnidad()).thenReturn(unidad);
        return c;
    }

    @Test
    void crearQuedaPendienteDeRevision() {
        when(contenidos.findByAsignaturaIgnoreCase("Matemática")).thenReturn(List.of());
        when(contenidos.save(any(Contenido.class))).thenAnswer(i -> i.getArgument(0));

        ContenidoDto creado = servicio.crear(dto("Matemática", "Unidad 1"));

        assertEquals(Estado.PENDIENTE, creado.estado());
        assertEquals(3, creado.maxIntentos());
        verify(contenidos).save(any(Contenido.class));
    }

    @Test
    void noPermiteOtraUnidadEnLaMismaAsignatura() {
        Contenido otro = existente("Matemática", "Unidad 1");
        when(contenidos.findByAsignaturaIgnoreCase("Matemática")).thenReturn(List.of(otro));

        assertThrows(ConflictoException.class, () -> servicio.crear(dto("Matemática", "Unidad 2")));
        verify(contenidos, never()).save(any());
    }

    @Test
    void noApruebaSinPruebaFinal() {
        when(contenidos.findById(1)).thenReturn(Optional.of(new Contenido()));
        when(preguntas.countByContenidoIdAndTipo(1, TipoActividad.DESAFIO)).thenReturn(2L);
        when(preguntas.countByContenidoIdAndTipo(1, TipoActividad.PRUEBA)).thenReturn(0L);

        assertThrows(ConflictoException.class, () -> servicio.revisar(1, new RevisionRequest(Estado.APROBADO, "")));
    }

    @Test
    void apruebaConDesafiosYPrueba() {
        when(contenidos.findById(1)).thenReturn(Optional.of(new Contenido()));
        when(preguntas.countByContenidoIdAndTipo(eq(1), any())).thenReturn(1L);

        assertEquals(Estado.APROBADO, servicio.revisar(1, new RevisionRequest(Estado.APROBADO, "")).estado());
    }

    @Test
    void rechazarExigeObservacionYQuitaLaAsignacion() {
        Contenido c = new Contenido();
        c.setAsignado(true);
        when(contenidos.findById(1)).thenReturn(Optional.of(c));

        assertThrows(ApiException.class, () -> servicio.revisar(1, new RevisionRequest(Estado.RECHAZADO, " ")));
        ContenidoDto r = servicio.revisar(1, new RevisionRequest(Estado.RECHAZADO, "Falta el ejemplo"));
        assertEquals(Estado.RECHAZADO, r.estado());
        assertFalse(r.asignado());
    }

    @Test
    void contenidoInexistenteDa404() {
        when(contenidos.findById(7)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> servicio.obtener(7));
    }
}
