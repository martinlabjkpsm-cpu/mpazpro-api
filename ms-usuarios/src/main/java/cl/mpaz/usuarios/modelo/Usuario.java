package cl.mpaz.usuarios.modelo;

import jakarta.persistence.*;

/** Una persona que usa la app. El PIN nunca se guarda en texto plano: solo su hash (PBKDF2). */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String usuario;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol = Rol.ESTUDIANTE;

    /** "sal:hash" en Base64. */
    @Column(name = "pin_hash", nullable = false, length = 200)
    private String pinHash;

    @Column(nullable = false)
    private boolean activo = true;

    /** Código de 6 dígitos para recuperar el PIN; null si no hay una recuperación en curso. */
    @Column(name = "codigo_recuperacion", length = 6)
    private String codigoRecuperacion;

    /** Fecha (epoch ms) en que vence el código. */
    @Column(name = "codigo_expira")
    private Long codigoExpira;

    @Column(name = "fecha_creacion", nullable = false)
    private long fechaCreacion = System.currentTimeMillis();

    public Usuario() {
    }

    public Usuario(String usuario, String nombre, String correo, Rol rol, String pinHash) {
        this.usuario = usuario;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.pinHash = pinHash;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public String getCodigoRecuperacion() { return codigoRecuperacion; }
    public void setCodigoRecuperacion(String codigoRecuperacion) { this.codigoRecuperacion = codigoRecuperacion; }
    public Long getCodigoExpira() { return codigoExpira; }
    public void setCodigoExpira(Long codigoExpira) { this.codigoExpira = codigoExpira; }
    public long getFechaCreacion() { return fechaCreacion; }
}
