package cl.mpaz.resultados.modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Un intento de un estudiante en un desafío o en la prueba final. Misma información que IntentoEntity de Room.
 * estudianteId y contenidoId son solo números: el contenido vive en otro microservicio (ms-contenidos),
 * por eso aquí no hay llave foránea hacia él.
 */
@Entity
@Table(name = "intento")
public class Intento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "estudiante_id", nullable = false)
    private Integer estudianteId;

    @Column(name = "contenido_id", nullable = false)
    private Integer contenidoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoActividad tipo;

    @Column(nullable = false)
    private int correctas;

    @Column(nullable = false)
    private int total;

    /** Cuándo se rindió, en milisegundos (igual que en la app). */
    @Column(nullable = false)
    private long fecha;

    @OneToMany(mappedBy = "intento", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Respuesta> respuestas = new ArrayList<>();

    public Intento() {
    }

    public void agregarRespuesta(Respuesta r) {
        r.setIntento(this);
        respuestas.add(r);
    }

    public Integer getId() { return id; }
    public Integer getEstudianteId() { return estudianteId; }
    public void setEstudianteId(Integer estudianteId) { this.estudianteId = estudianteId; }
    public Integer getContenidoId() { return contenidoId; }
    public void setContenidoId(Integer contenidoId) { this.contenidoId = contenidoId; }
    public TipoActividad getTipo() { return tipo; }
    public void setTipo(TipoActividad tipo) { this.tipo = tipo; }
    public int getCorrectas() { return correctas; }
    public void setCorrectas(int correctas) { this.correctas = correctas; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public long getFecha() { return fecha; }
    public void setFecha(long fecha) { this.fecha = fecha; }
    public List<Respuesta> getRespuestas() { return respuestas; }
}
