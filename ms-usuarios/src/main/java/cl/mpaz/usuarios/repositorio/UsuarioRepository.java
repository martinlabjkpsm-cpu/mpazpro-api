package cl.mpaz.usuarios.repositorio;

import cl.mpaz.usuarios.modelo.Rol;
import cl.mpaz.usuarios.modelo.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data genera las consultas a partir del nombre del método. */
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsuario(String usuario);

    List<Usuario> findAllByOrderByIdAsc();

    List<Usuario> findByRolOrderByIdAsc(Rol rol);

    boolean existsByUsuario(String usuario);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByUsuarioAndIdNot(String usuario, Integer id);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Integer id);

    long countByRolAndActivoTrue(Rol rol);
}
