package cl.mpaz.contenidos.repositorio;

import cl.mpaz.contenidos.modelo.Pregunta;
import cl.mpaz.contenidos.modelo.TipoActividad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreguntaRepository extends JpaRepository<Pregunta, Integer> {

    List<Pregunta> findByContenidoIdOrderByTipoAscDificultadAsc(Integer contenidoId);

    List<Pregunta> findByContenidoIdAndTipoOrderByDificultadAsc(Integer contenidoId, TipoActividad tipo);

    long countByContenidoIdAndTipo(Integer contenidoId, TipoActividad tipo);
}
