package cl.mpaz.contenidos.modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Un objetivo de aprendizaje (OA) con su material. Misma información que ContenidoEntity de Room. */
@Entity
@Table(name = "contenido")
public class Contenido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 60)
    private String asignatura;

    @Column(nullable = false, length = 120)
    private String unidad = "";

    @Column(nullable = false, length = 120)
    private String eje = "";

    @Column(name = "codigo_oa", nullable = false, length = 20)
    private String codigoOa;

    @Column(nullable = false, length = 500)
    private String objetivo;

    @Column(nullable = false, length = 2000)
    private String explicacion;

    @Column(nullable = false, length = 1000)
    private String ejemplo = "";

    @Column(name = "recurso_referencia", nullable = false, length = 255)
    private String recursoReferencia = "";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "observacion_utp", nullable = false, length = 500)
    private String observacionUtp = "";

    /** El docente lo dejó visible para el curso. */
    @Column(nullable = false)
    private boolean asignado = false;

    /** Intentos de la prueba final (1 a 5). */
    @Column(name = "max_intentos", nullable = false)
    private int maxIntentos = 3;

    @Column(name = "informe_validado", nullable = false)
    private boolean informeValidado = false;

    @Column(name = "comentario_docente", nullable = false, length = 1000)
    private String comentarioDocente = "";

    /** Fecha de validación del informe en milisegundos (igual que en la app). */
    @Column(name = "fecha_validacion")
    private Long fechaValidacion;

    @Column(name = "intentos_al_validar", nullable = false)
    private int intentosAlValidar = 0;

    /** Al borrar un contenido se borran sus preguntas (cascade + orphanRemoval). */
    @OneToMany(mappedBy = "contenido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("tipo ASC, dificultad ASC")
    private List<Pregunta> preguntas = new ArrayList<>();

    public Contenido() {
    }

    public void agregarPregunta(Pregunta p) {
        p.setContenido(this);
        preguntas.add(p);
    }

    public Integer getId() { return id; }
    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public String getEje() { return eje; }
    public void setEje(String eje) { this.eje = eje; }
    public String getCodigoOa() { return codigoOa; }
    public void setCodigoOa(String codigoOa) { this.codigoOa = codigoOa; }
    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }
    public String getExplicacion() { return explicacion; }
    public void setExplicacion(String explicacion) { this.explicacion = explicacion; }
    public String getEjemplo() { return ejemplo; }
    public void setEjemplo(String ejemplo) { this.ejemplo = ejemplo; }
    public String getRecursoReferencia() { return recursoReferencia; }
    public void setRecursoReferencia(String recursoReferencia) { this.recursoReferencia = recursoReferencia; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public String getObservacionUtp() { return observacionUtp; }
    public void setObservacionUtp(String observacionUtp) { this.observacionUtp = observacionUtp; }
    public boolean isAsignado() { return asignado; }
    public void setAsignado(boolean asignado) { this.asignado = asignado; }
    public int getMaxIntentos() { return maxIntentos; }
    public void setMaxIntentos(int maxIntentos) { this.maxIntentos = maxIntentos; }
    public boolean isInformeValidado() { return informeValidado; }
    public void setInformeValidado(boolean informeValidado) { this.informeValidado = informeValidado; }
    public String getComentarioDocente() { return comentarioDocente; }
    public void setComentarioDocente(String comentarioDocente) { this.comentarioDocente = comentarioDocente; }
    public Long getFechaValidacion() { return fechaValidacion; }
    public void setFechaValidacion(Long fechaValidacion) { this.fechaValidacion = fechaValidacion; }
    public int getIntentosAlValidar() { return intentosAlValidar; }
    public void setIntentosAlValidar(int intentosAlValidar) { this.intentosAlValidar = intentosAlValidar; }
    public List<Pregunta> getPreguntas() { return preguntas; }
}
