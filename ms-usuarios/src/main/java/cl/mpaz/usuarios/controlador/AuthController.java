package cl.mpaz.usuarios.controlador;

import cl.mpaz.usuarios.dto.UsuarioDtos.LoginRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.RecuperacionDto;
import cl.mpaz.usuarios.dto.UsuarioDtos.RecuperarRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.RegistroRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.RestablecerRequest;
import cl.mpaz.usuarios.dto.UsuarioDtos.UsuarioDto;
import cl.mpaz.usuarios.servicio.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Acceso: inicio de sesión, registro y recuperación de PIN. */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Acceso", description = "Login, registro y recuperación de PIN")
public class AuthController {

    private final UsuarioService servicio;

    public AuthController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "401 si el usuario o el PIN no coinciden; 403 si la cuenta está desactivada.")
    public UsuarioDto login(@Valid @RequestBody LoginRequest req) {
        return servicio.login(req);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrarse", description = "Crea un ESTUDIANTE. 409 si el usuario o el correo ya existen.")
    public UsuarioDto registrar(@Valid @RequestBody RegistroRequest req) {
        return servicio.registrar(req);
    }

    @PostMapping("/recuperar")
    @Operation(summary = "Pedir código de recuperación", description = "El usuario y el correo deben coincidir. El código vence en 10 minutos.")
    public RecuperacionDto recuperar(@Valid @RequestBody RecuperarRequest req) {
        return servicio.solicitarRecuperacion(req);
    }

    @PostMapping("/restablecer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Restablecer PIN con el código", description = "400 si el código no es válido o venció.")
    public void restablecer(@Valid @RequestBody RestablecerRequest req) {
        servicio.restablecer(req);
    }
}
