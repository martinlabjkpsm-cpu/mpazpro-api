package cl.mpaz.usuarios.servicio;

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
import cl.mpaz.usuarios.excepcion.NoEncontradoException;
import cl.mpaz.usuarios.modelo.Rol;
import cl.mpaz.usuarios.modelo.Usuario;
import cl.mpaz.usuarios.repositorio.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas del negocio de usuarios:
 * - usuario y correo son únicos (409);
 * - el registro público crea siempre un ESTUDIANTE;
 * - un usuario desactivado no puede iniciar sesión (403);
 * - el código de recuperación dura 10 minutos y sirve una sola vez;
 * - no se puede eliminar, desactivar ni quitar el rol al último administrador activo (409).
 */
@Service
public class UsuarioService {

    static final long DURACION_CODIGO_MS = 10 * 60 * 1000;

    private final UsuarioRepository usuarios;
    private final Claves claves;

    public UsuarioService(UsuarioRepository usuarios, Claves claves) {
        this.usuarios = usuarios;
        this.claves = claves;
    }

    // ---------- Acceso ----------

    @Transactional(readOnly = true)
    public UsuarioDto login(LoginRequest req) {
        Usuario u = usuarios.findByUsuario(req.usuario().trim())
                .filter(x -> claves.coincide(req.pin(), x.getPinHash()))
                .orElseThrow(() -> new NoAutorizadoException("Usuario o PIN incorrectos"));
        if (!u.isActivo()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La cuenta está desactivada. Contacta al administrador");
        }
        return UsuarioDto.de(u);
    }

    @Transactional
    public UsuarioDto registrar(RegistroRequest req) {
        validarUnicos(req.usuario(), req.correo(), null);
        Usuario u = new Usuario(req.usuario(), req.nombre().trim(), req.correo().trim(), Rol.ESTUDIANTE, claves.cifrar(req.pin()));
        return UsuarioDto.de(usuarios.save(u));
    }

    @Transactional
    public RecuperacionDto solicitarRecuperacion(RecuperarRequest req) {
        Usuario u = usuarios.findByUsuario(req.usuario().trim())
                .filter(x -> x.getCorreo().equalsIgnoreCase(req.correo().trim()))
                .orElseThrow(() -> new NoEncontradoException("No existe un usuario con ese correo"));
        String codigo = claves.codigo();
        long expira = System.currentTimeMillis() + DURACION_CODIGO_MS;
        u.setCodigoRecuperacion(codigo);
        u.setCodigoExpira(expira);
        return new RecuperacionDto("Código enviado a " + u.getCorreo(), codigo, expira);
    }

    @Transactional
    public void restablecer(RestablecerRequest req) {
        Usuario u = usuarios.findByUsuario(req.usuario().trim())
                .orElseThrow(() -> new NoEncontradoException("Usuario no encontrado"));
        boolean valido = req.codigo().equals(u.getCodigoRecuperacion())
                && u.getCodigoExpira() != null && u.getCodigoExpira() >= System.currentTimeMillis();
        if (!valido) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El código no es válido o ya venció");
        }
        u.setPinHash(claves.cifrar(req.pinNuevo()));
        u.setCodigoRecuperacion(null);   // el código sirve una sola vez
        u.setCodigoExpira(null);
    }

    @Transactional
    public UsuarioDto actualizarPerfil(Integer id, PerfilRequest req) {
        Usuario u = buscar(id);
        if (!claves.coincide(req.pinActual(), u.getPinHash())) {
            throw new NoAutorizadoException("El PIN actual no es correcto");
        }
        validarUnicos(u.getUsuario(), req.correo(), id);
        u.setNombre(req.nombre().trim());
        u.setCorreo(req.correo().trim());
        if (req.pinNuevo() != null && !req.pinNuevo().isBlank()) {
            u.setPinHash(claves.cifrar(req.pinNuevo()));
        }
        return UsuarioDto.de(u);
    }

    // ---------- Administración (CRUD) ----------

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar(Rol rol) {
        List<Usuario> lista = rol == null ? usuarios.findAllByOrderByIdAsc() : usuarios.findByRolOrderByIdAsc(rol);
        return lista.stream().map(UsuarioDto::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtener(Integer id) {
        return UsuarioDto.de(buscar(id));
    }

    @Transactional
    public UsuarioDto crear(UsuarioAdminRequest req) {
        if (req.pin() == null || req.pin().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El PIN es obligatorio al crear un usuario");
        }
        validarUnicos(req.usuario(), req.correo(), null);
        Usuario u = new Usuario(req.usuario(), req.nombre().trim(), req.correo().trim(), req.rol(), claves.cifrar(req.pin()));
        u.setActivo(req.activo() == null || req.activo());
        return UsuarioDto.de(usuarios.save(u));
    }

    @Transactional
    public UsuarioDto actualizar(Integer id, UsuarioAdminRequest req) {
        Usuario u = buscar(id);
        boolean activo = req.activo() == null ? u.isActivo() : req.activo();
        boolean dejaDeSerAdmin = u.getRol() == Rol.ADMINISTRADOR && (req.rol() != Rol.ADMINISTRADOR || !activo);
        if (dejaDeSerAdmin) {
            protegerUltimoAdministrador(u);
        }
        validarUnicos(req.usuario(), req.correo(), id);
        u.setUsuario(req.usuario());
        u.setNombre(req.nombre().trim());
        u.setCorreo(req.correo().trim());
        u.setRol(req.rol());
        u.setActivo(activo);
        if (req.pin() != null && !req.pin().isBlank()) {
            u.setPinHash(claves.cifrar(req.pin()));
        }
        return UsuarioDto.de(u);
    }

    @Transactional
    public void eliminar(Integer id) {
        Usuario u = buscar(id);
        if (u.getRol() == Rol.ADMINISTRADOR) {
            protegerUltimoAdministrador(u);
        }
        usuarios.delete(u);
    }

    // ---------- Apoyo ----------

    private Usuario buscar(Integer id) {
        return usuarios.findById(id).orElseThrow(() -> new NoEncontradoException("Usuario " + id + " no encontrado"));
    }

    private void validarUnicos(String usuario, String correo, Integer idActual) {
        boolean usuarioTomado = idActual == null ? usuarios.existsByUsuario(usuario) : usuarios.existsByUsuarioAndIdNot(usuario, idActual);
        if (usuarioTomado) {
            throw new ConflictoException("El usuario \"" + usuario + "\" ya existe");
        }
        boolean correoTomado = idActual == null ? usuarios.existsByCorreoIgnoreCase(correo.trim())
                : usuarios.existsByCorreoIgnoreCaseAndIdNot(correo.trim(), idActual);
        if (correoTomado) {
            throw new ConflictoException("El correo " + correo.trim() + " ya está registrado");
        }
    }

    private void protegerUltimoAdministrador(Usuario u) {
        if (u.isActivo() && usuarios.countByRolAndActivoTrue(Rol.ADMINISTRADOR) <= 1) {
            throw new ConflictoException("Debe quedar al menos un administrador activo");
        }
    }
}
