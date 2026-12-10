package cl.mpaz.usuarios.servicio;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cl.mpaz.usuarios.dto.UsuarioDtos.LoginRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.PerfilRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.RecuperacionDto;
import cl.mpaz.usuarios.dto.UsuarioDtos.RecuperarRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.RegistroRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.RestablecerRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.UsuarioAdminRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.UsuarioDto;
import cl.mpaz.usuarios.excepcion.ApiException;
import cl.mpaz.usuarios.excepcion.ConflictoException;
import cl.mpaz.usuarios.excepcion.NoAutorizadoException;
import cl.mpaz.usuarios.modelo.Rol;
import cl.mpaz.usuarios.modelo.Usuario;
import cl.mpaz.usuarios.repositorio.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Reglas de usuarios sin base de datos: el repositorio es un mock de Mockito y Claves es la real. */
class UsuarioServiceTest {

    private UsuarioRepository repo;
    private final Claves claves = new Claves();
    private UsuarioService servicio;

    @BeforeEach
    void preparar() {
        repo = mock(UsuarioRepository.class);
        servicio = new UsuarioService(repo, claves);
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Usuario usuario(int id, String nombre, Rol rol, String pin) {
        Usuario u = new Usuario(nombre, "Nombre " + nombre, nombre + "@mpaz.cl", rol, claves.cifrar(pin));
        u.setId(id);
        return u;
    }

    @Test
    void elPinSeGuardaCifradoYSeVerifica() {
        String hash = claves.cifrar("1234");
        assertNotEquals("1234", hash);
        assertTrue(claves.coincide("1234", hash));
        assertFalse(claves.coincide("9999", hash));
    }

    @Test
    void loginCorrectoDevuelveElUsuarioSinPin() {
        when(repo.findByUsuario("docente01")).thenReturn(Optional.of(usuario(2, "docente01", Rol.DOCENTE, "1234")));
        UsuarioDto dto = servicio.login(new LoginRequest("docente01", "1234"));
        assertEquals(Rol.DOCENTE, dto.rol());
        assertEquals(2, dto.id());
    }

    @Test
    void loginConPinIncorrectoDa401() {
        when(repo.findByUsuario("docente01")).thenReturn(Optional.of(usuario(2, "docente01", Rol.DOCENTE, "1234")));
        assertThrows(NoAutorizadoException.class, () -> servicio.login(new LoginRequest("docente01", "0000")));
    }

    @Test
    void cuentaDesactivadaNoPuedeEntrar() {
        Usuario u = usuario(3, "est01", Rol.ESTUDIANTE, "1111");
        u.setActivo(false);
        when(repo.findByUsuario("est01")).thenReturn(Optional.of(u));
        ApiException e = assertThrows(ApiException.class, () -> servicio.login(new LoginRequest("est01", "1111")));
        assertEquals(403, e.getEstado().value());
    }

    @Test
    void elRegistroCreaSiempreUnEstudiante() {
        UsuarioDto dto = servicio.registrar(new RegistroRequest("est03", "Estudiante 03", "est03@mpaz.cl", "2222"));
        assertEquals(Rol.ESTUDIANTE, dto.rol());
    }

    @Test
    void usuarioRepetidoDa409() {
        when(repo.existsByUsuario("est01")).thenReturn(true);
        assertThrows(ConflictoException.class,
                () -> servicio.registrar(new RegistroRequest("est01", "Otro", "otro@mpaz.cl", "2222")));
    }

    @Test
    void recuperarYRestablecerElPin() {
        Usuario u = usuario(3, "est01", Rol.ESTUDIANTE, "1111");
        when(repo.findByUsuario("est01")).thenReturn(Optional.of(u));

        RecuperacionDto r = servicio.solicitarRecuperacion(new RecuperarRequest("est01", "EST01@mpaz.cl"));
        assertEquals(6, r.codigo().length());

        servicio.restablecer(new RestablecerRequest("est01", r.codigo(), "4321"));
        assertTrue(claves.coincide("4321", u.getPinHash()));
        assertNull(u.getCodigoRecuperacion());   // el código sirve una sola vez
    }

    @Test
    void codigoIncorrectoDa400() {
        Usuario u = usuario(3, "est01", Rol.ESTUDIANTE, "1111");
        u.setCodigoRecuperacion("123456");
        u.setCodigoExpira(System.currentTimeMillis() + 60_000);
        when(repo.findByUsuario("est01")).thenReturn(Optional.of(u));
        ApiException e = assertThrows(ApiException.class,
                () -> servicio.restablecer(new RestablecerRequest("est01", "000000", "4321")));
        assertEquals(400, e.getEstado().value());
    }

    @Test
    void elPerfilExigeElPinActual() {
        when(repo.findById(2)).thenReturn(Optional.of(usuario(2, "docente01", Rol.DOCENTE, "1234")));
        assertThrows(NoAutorizadoException.class,
                () -> servicio.actualizarPerfil(2, new PerfilRequest("Docente", "d@mpaz.cl", "0000", "")));
        UsuarioDto dto = servicio.actualizarPerfil(2, new PerfilRequest("Docente 3.º B", "d@mpaz.cl", "1234", ""));
        assertEquals("Docente 3.º B", dto.nombre());
    }

    @Test
    void noSeEliminaAlUltimoAdministrador() {
        when(repo.findById(5)).thenReturn(Optional.of(usuario(5, "admin01", Rol.ADMINISTRADOR, "1234")));
        when(repo.countByRolAndActivoTrue(Rol.ADMINISTRADOR)).thenReturn(1L);
        assertThrows(ConflictoException.class, () -> servicio.eliminar(5));
        verify(repo, never()).delete(any());
    }

    @Test
    void elAdministradorCreaUsuariosConCualquierRol() {
        UsuarioDto dto = servicio.crear(new UsuarioAdminRequest("utp02", "UTP 2", "utp02@mpaz.cl", Rol.UTP, "1234", true));
        assertEquals(Rol.UTP, dto.rol());
        assertThrows(ApiException.class,
                () -> servicio.crear(new UsuarioAdminRequest("utp03", "UTP 3", "utp03@mpaz.cl", Rol.UTP, "", true)));
    }
}
