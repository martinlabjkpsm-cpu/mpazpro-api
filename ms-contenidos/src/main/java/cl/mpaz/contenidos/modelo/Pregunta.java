package cl.mpaz.contenidos.modelo;

import jakarta.persistence.*;

/** Pregunta de desafío o de prueba final con tres alternativas. Misma información que PreguntaEntity de Room. */
@Entity
@Table(name = "pregunta")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "contenido_id", nullable = false)
    private Contenido contenido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoActividad tipo;

    @Column(nullable = false, length = 300)
    private String enunciado;

    @Column(name = "opcion_a", nullable = false, length = 150)
    private String opcionA;

    @Column(name = "opcion_b", nullable = false, length = 150)
    private String opcionB;

    @Column(name = "opcion_c", nullable = false, length = 150)
    private String opcionC;

    /** 0 = A, 1 = B, 2 = C. */
    @Column(nullable = false)
    private int correcta;

    /** 1 a 3: los desafíos se muestran de menor a mayor. */
    @Column(nullable = false)
    private int dificultad;

    /** Retroalimentación al responder. */
    @Column(nullable = false, length = 300)
    private String ayuda;

    public Pregunta() {
    }

    public Pregunta(TipoActividad tipo, String enunciado, String opcionA, String opcionB, String opcionC,
                    int correcta, int dificultad, String ayuda) {
        this.tipo = tipo;
        this.enunciado = enunciado;
        this.opcionA = opcionA;
        this.opcionB = opcionB;
        this.opcionC = opcionC;
        this.correcta = correcta;
        this.dificultad = dificultad;
        this.ayuda = ayuda;
    }

    public Integer getId() { return id; }
    public Contenido getContenido() { return contenido; }
    public void setContenido(Contenido contenido) { this.contenido = contenido; }
    public TipoActividad getTipo() { return tipo; }
    public void setTipo(TipoActividad tipo) { this.tipo = tipo; }
    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }
    public String getOpcionA() { return opcionA; }
    public void setOpcionA(String opcionA) { this.opcionA = opcionA; }
    public String getOpcionB() { return opcionB; }
    public void setOpcionB(String opcionB) { this.opcionB = opcionB; }
    public String getOpcionC() { return opcionC; }
    public void setOpcionC(String opcionC) { this.opcionC = opcionC; }
    public int getCorrecta() { return correcta; }
    public void setCorrecta(int correcta) { this.correcta = correcta; }
    public int getDificultad() { return dificultad; }
    public void setDificultad(int dificultad) { this.dificultad = dificultad; }
    public String getAyuda() { return ayuda; }
    public void setAyuda(String ayuda) { this.ayuda = ayuda; }
}
