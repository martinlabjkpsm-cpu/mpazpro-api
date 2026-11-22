package cl.mpaz.resultados.repositorio;

import cl.mpaz.resultados.modelo.Intento;
import cl.mpaz.resultados.modelo.TipoActividad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IntentoRepository extends JpaRepository<Intento, Integer> {

    /** Cada filtro es opcional: si llega null, no se aplica. */
    @Query("""
            select i from Intento i
            where (:estudianteId is null or i.estudianteId = :estudianteId)
              and (:contenidoId is null or i.contenidoId = :contenidoId)
              and (:tipo is null or i.tipo = :tipo)
            order by i.fecha asc, i.id asc
            """)
    List<Intento> buscar(@Param("estudianteId") Integer estudianteId,
                         @Param("contenidoId") Integer contenidoId,
                         @Param("tipo") TipoActividad tipo);

    long countByEstudianteIdAndContenidoIdAndTipo(Integer estudianteId, Integer contenidoId, TipoActividad tipo);
}
