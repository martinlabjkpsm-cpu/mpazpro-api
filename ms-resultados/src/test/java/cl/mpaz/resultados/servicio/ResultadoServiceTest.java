package cl.mpaz.resultados.servicio;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cl.mpaz.resultados.dto.ResultadoDtos.IntentoDto;
import cl.mpaz.resultados.dto.ResultadoDtos.IntentoRequest;
import cl.mpaz.resultados.dto.ResultadoDtos.RespuestaDto;
import cl.mpaz.resultados.excepcion.NoEncontradoException;
import cl.mpaz.resultados.modelo.Intento;
import cl.mpaz.resultados.modelo.TipoActividad;
import cl.mpaz.resultados.repositorio.IntentoRepository;
import cl.mpaz.resultados.repositorio.RespuestaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ResultadoServiceTest {

    private IntentoRepository intentos;
    private ResultadoService servicio;

    @BeforeEach
    void preparar() {
        intentos = mock(IntentoRepository.class);
        servicio = new ResultadoService(intentos, mock(RespuestaRepository.class));
    }

    @Test
    void registrarCuentaCorrectasYTotal() {
        when(intentos.save(any(Intento.class))).thenAnswer(i -> i.getArgument(0));
        IntentoRequest req = new IntentoRequest(3, 1, TipoActividad.PRUEBA, 1000L, List.of(
                new RespuestaDto(null, null, 4, true, 1),
                new RespuestaDto(null, null, 5, false, 2),
                new RespuestaDto(null, null, 6, true, 2)));

        IntentoDto r = servicio.registrar(req);

        assertEquals(2, r.correctas());
        assertEquals(3, r.total());
        assertEquals(1000L, r.fecha());
        assertEquals(3, r.respuestas().size());
    }

    @Test
    void sinFechaUsaLaHoraDelServidor() {
        when(intentos.save(any(Intento.class))).thenAnswer(i -> i.getArgument(0));
        long antes = System.currentTimeMillis();

        IntentoDto r = servicio.registrar(new IntentoRequest(3, 1, TipoActividad.DESAFIO, null,
                List.of(new RespuestaDto(null, null, 1, true, 1))));

        assertTrue(r.fecha() >= antes);
    }

    @Test
    void intentoInexistenteDa404() {
        when(intentos.findById(9)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> servicio.obtener(9));
    }
}
