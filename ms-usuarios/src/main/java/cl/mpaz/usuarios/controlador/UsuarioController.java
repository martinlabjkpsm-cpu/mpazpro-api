package cl.mpaz.usuarios.controlador;

import cl.mpaz.usuarios.dto.UsuarioDtos.PerfilRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.UsuarioAdminRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.UsuarioDto;
import cl.mpaz.usuarios.modelo.Rol;
import cl.mpaz.usuarios.servicio.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** CRUD de usuarios (administrador) y edición del perfil propio (todos). */
@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Administración de usuarios y perfil")
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios", description = "Filtro opcional ?rol=ESTUDIANTE")
    public List<UsuarioDto> listar(@RequestParam(required = false) Rol rol) {
        return servicio.listar(rol);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un usuario", description = "404 si no existe.")
    public UsuarioDto obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear usuario", description = "Administrador. Puede asignar cualquier rol. 409 si el usuario o el correo ya existen.")
    public UsuarioDto crear(@Valid @RequestBody UsuarioAdminRequest req) {
        return servicio.crear(req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar usuario", description = "Administrador. PIN vacío = no se cambia. 409 si se deja sin administradores.")
    public UsuarioDto actualizar(@PathVariable Integer id, @Valid @RequestBody UsuarioAdminRequest req) {
        return servicio.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar usuario", description = "Administrador. 409 si es el último administrador activo.")
    public void eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
    }

    @PutMapping("/{id}/perfil")
    @Operation(summary = "Editar mi perfil", description = "Nombre, correo y PIN. Exige el PIN actual (401 si no coincide).")
    public UsuarioDto perfil(@PathVariable Integer id, @Valid @RequestBody PerfilRequest req) {
        return servicio.actualizarPerfil(id, req);
    }
}
