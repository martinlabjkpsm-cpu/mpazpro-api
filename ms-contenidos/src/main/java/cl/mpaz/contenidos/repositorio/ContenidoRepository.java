package cl.mpaz.contenidos.repositorio;

import cl.mpaz.contenidos.modelo.Contenido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data genera las consultas a partir del nombre del método. */
public interface ContenidoRepository extends JpaRepository<Contenido, Integer> {

    List<Contenido> findAllByOrderByAsignaturaAscIdAsc();

    List<Contenido> findByAsignaturaIgnoreCase(String asignatura);
}
