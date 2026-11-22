package cl.mpaz.resultados.repositorio;

import cl.mpaz.resultados.modelo.Respuesta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaRepository extends JpaRepository<Respuesta, Integer> {

    List<Respuesta> findByIntentoIdInOrderByIdAsc(List<Integer> intentoIds);
}
