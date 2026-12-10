package cl.mpaz.usuarios.dto;

import cl.mpaz.usuarios.modelo.Rol;
import cl.mpaz.usuarios.modelo.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que entran y salen de la API. Las respuestas NUNCA incluyen el PIN ni su hash.
 * Los nombres de los campos son los mismos de UsuarioEntity en la app.
 */
public final class UsuarioDtos {

    private UsuarioDtos() {
    }

    public static final String PATRON_USUARIO = "^[a-z0-9]{4,20}$";
    public static final String PATRON_PIN = "^\\d{4}$";

    /** Respuesta: un usuario sin datos sensibles. */
    public record UsuarioDto(Integer id, String usuario, String nombre, String correo, Rol rol, boolean activo) {
        public static UsuarioDto de(Usuario u) {
            return new UsuarioDto(u.getId(), u.getUsuario(), u.getNombre(), u.getCorreo(), u.getRol(), u.isActivo());
        }
    }

    public record LoginRequest(
            @Schema(example = "docente01") @NotBlank(message = "El usuario es obligatorio") String usuario,
            @Schema(example = "1234") @NotBlank(message = "El PIN es obligatorio") String pin) {
    }

    /** Registro público: siempre crea un ESTUDIANTE. Otros roles los asigna el administrador. */
    public record RegistroRequest(
            @Schema(example = "est03") @NotBlank @Pattern(regexp = PATRON_USUARIO, message = "Usuario: 4 a 20 minúsculas o números") String usuario,
            @Schema(example = "Estudiante 03") @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 60, message = "Nombre: 3 a 60 caracteres") String nombre,
            @Schema(example = "est03@mpaz.cl") @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") @Size(max = 120) String correo,
            @Schema(example = "1111") @NotBlank @Pattern(regexp = PATRON_PIN, message = "El PIN tiene 4 números") String pin) {
    }

    public record RecuperarRequest(
            @Schema(example = "est01") @NotBlank(message = "El usuario es obligatorio") String usuario,
            @Schema(example = "est01@mpaz.cl") @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") String correo) {
    }

    /** En un sistema real el código se enviaría por correo; en el MVP la app lo muestra como notificación. */
    public record RecuperacionDto(String mensaje, String codigo, long expiraEn) {
    }

    public record RestablecerRequest(
            @NotBlank(message = "El usuario es obligatorio") String usuario,
            @Schema(example = "123456") @NotBlank @Pattern(regexp = "^\\d{6}$", message = "El código tiene 6 números") String codigo,
            @Schema(example = "2222") @NotBlank @Pattern(regexp = PATRON_PIN, message = "El PIN tiene 4 números") String pinNuevo) {
    }

    /** Cada usuario edita su propio perfil. Para cambiar el PIN debe enviar el actual. */
    public record PerfilRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 60, message = "Nombre: 3 a 60 caracteres") String nombre,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") @Size(max = 120) String correo,
            @Schema(example = "1234") @NotBlank(message = "Escribe tu PIN actual") String pinActual,
            @Schema(example = "") @Pattern(regexp = "^$|^\\d{4}$", message = "El PIN nuevo tiene 4 números") String pinNuevo) {
    }

    /** Administrador: crear (POST, PIN obligatorio) o editar (PUT, PIN vacío = no cambiar). */
    public record UsuarioAdminRequest(
            @NotBlank @Pattern(regexp = PATRON_USUARIO, message = "Usuario: 4 a 20 minúsculas o números") String usuario,
            @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 60, message = "Nombre: 3 a 60 caracteres") String nombre,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") @Size(max = 120) String correo,
            @Schema(example = "DOCENTE") @NotNull(message = "El rol es obligatorio") Rol rol,
            @Schema(example = "1234") @Pattern(regexp = "^$|^\\d{4}$", message = "El PIN tiene 4 números") String pin,
            Boolean activo) {
    }
}
