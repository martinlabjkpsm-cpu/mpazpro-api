package cl.mpaz.resultados.modelo;

import jakarta.persistence.*;

/** La alternativa que eligió el estudiante en una pregunta. Misma información que RespuestaEntity de Room. */
@Entity
@Table(name = "respuesta")
public class Respuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "intento_id", nullable = false)
    private Intento intento;

    /** Id de la pregunta en ms-contenidos. */
    @Column(name = "pregunta_id", nullable = false)
    private Integer preguntaId;

    @Column(name = "es_correcta", nullable = false)
    private boolean esCorrecta;

    /** 0 = A, 1 = B, 2 = C, -1 = sin responder. */
    @Column(name = "opcion_elegida", nullable = false)
    private int opcionElegida = -1;

    public Respuesta() {
    }

    public Respuesta(Integer preguntaId, boolean esCorrecta, int opcionElegida) {
        this.preguntaId = preguntaId;
        this.esCorrecta = esCorrecta;
        this.opcionElegida = opcionElegida;
    }

    public Integer getId() { return id; }
    public Intento getIntento() { return intento; }
    public void setIntento(Intento intento) { this.intento = intento; }
    public Integer getPreguntaId() { return preguntaId; }
    public boolean isEsCorrecta() { return esCorrecta; }
    public int getOpcionElegida() { return opcionElegida; }
}
