package cl.mpaz.usuarios.config;

import cl.mpaz.usuarios.modelo.Rol;
import cl.mpaz.usuarios.modelo.Usuario;
import cl.mpaz.usuarios.repositorio.UsuarioRepository;
import cl.mpaz.usuarios.servicio.Claves;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga los usuarios ficticios solo si la tabla está vacía.
 * Mismo orden que DatosIniciales.kt de la app: utp01 = 1, docente01 = 2, est01 = 3, est02 = 4,
 * así los ids coinciden con los estudianteId que ya existen en ms-resultados. admin01 queda con id 5.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final Claves claves;

    public DatosIniciales(UsuarioRepository usuarios, Claves claves) {
        this.usuarios = usuarios;
        this.claves = claves;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.count() > 0) {
            return;
        }
        crear("utp01", "Jefatura UTP", Rol.UTP, "1234");
        crear("docente01", "Docente 3.º A", Rol.DOCENTE, "1234");
        crear("est01", "Estudiante 01", Rol.ESTUDIANTE, "1111");
        crear("est02", "Estudiante 02", Rol.ESTUDIANTE, "1111");
        crear("admin01", "Administración", Rol.ADMINISTRADOR, "1234");
    }

    private void crear(String usuario, String nombre, Rol rol, String pin) {
        usuarios.save(new Usuario(usuario, nombre, usuario + "@mpaz.cl", rol, claves.cifrar(pin)));
    }
}
