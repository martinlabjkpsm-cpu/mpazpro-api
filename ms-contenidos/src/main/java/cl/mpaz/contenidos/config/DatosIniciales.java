package cl.mpaz.contenidos.config;

import static cl.mpaz.contenidos.modelo.TipoActividad.DESAFIO;
import static cl.mpaz.contenidos.modelo.TipoActividad.PRUEBA;

import cl.mpaz.contenidos.modelo.Contenido;
import cl.mpaz.contenidos.modelo.Estado;
import cl.mpaz.contenidos.modelo.Pregunta;
import cl.mpaz.contenidos.repositorio.ContenidoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga los mismos datos ficticios que DatosIniciales.kt de la app, solo si la tabla está vacía.
 * Una unidad por asignatura, contenidos de elaboración propia.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final ContenidoRepository contenidos;

    public DatosIniciales(ContenidoRepository contenidos) {
        this.contenidos = contenidos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (contenidos.count() > 0) {
            return;
        }

        Contenido ma = contenido("Matemática", "Unidad 1: Números hasta 1 000", "Números y operaciones", "MA03 OA 01",
                "Contar números del 0 al 1 000 de 5 en 5, de 10 en 10 y de 100 en 100.",
                "Contar de 10 en 10 es como subir una escalera donde cada peldaño suma 10: 120, 130, 140. "
                        + "De 100 en 100 cambian las centenas: 300, 400, 500.",
                "Si cuento de 100 en 100 desde 200: 200, 300, 400, 500.",
                "Currículum Nacional (Mineduc) – elaboración propia", Estado.APROBADO, true);
        ma.agregarPregunta(new Pregunta(DESAFIO, "¿Qué sigue? 130, 140, 150, ___", "151", "160", "250", 1, 1, "De 10 en 10: 150 + 10 = 160."));
        ma.agregarPregunta(new Pregunta(DESAFIO, "Cuenta de 5 en 5: 315, 320, 325, ___", "330", "326", "335", 0, 2, "Sumamos 5: 325 + 5 = 330."));
        ma.agregarPregunta(new Pregunta(DESAFIO, "Hacia atrás de 100 en 100: 870, 770, ___", "760", "670", "570", 1, 3, "Restamos 100: 770 - 100 = 670."));
        ma.agregarPregunta(new Pregunta(PRUEBA, "¿Qué sigue? 400, 500, 600, ___", "610", "700", "601", 1, 1, "De 100 en 100."));
        ma.agregarPregunta(new Pregunta(PRUEBA, "De 10 en 10: 482, 492, 502, ___", "512", "503", "602", 0, 2, "502 + 10 = 512."));
        ma.agregarPregunta(new Pregunta(PRUEBA, "¿Qué número falta? 255, 260, ___, 270", "261", "275", "265", 2, 3, "260 + 5 = 265."));
        contenidos.save(ma);

        Contenido le = contenido("Lenguaje", "Unidad 1: Leer y comprender narraciones", "Lectura", "LE03 OA 04",
                "Comprender narraciones: personajes, ambiente y secuencia de acciones.",
                "Cuento: Tomás vivía junto al mar. Una noche de niebla la luz del faro no se veía, "
                        + "así que tocó la campana y los pescadores llegaron a salvo.",
                "Personaje: Tomás. Ambiente: junto al mar, de noche. Problema: la niebla.",
                "Currículum Nacional (Mineduc) – cuento de elaboración propia", Estado.APROBADO, false);
        le.agregarPregunta(new Pregunta(DESAFIO, "¿Quién es el personaje principal?", "Un pescador", "Tomás", "El faro", 1, 1, "La historia trata de Tomás."));
        le.agregarPregunta(new Pregunta(DESAFIO, "¿Dónde ocurre la historia?", "Junto al mar", "En un bosque", "En la ciudad", 0, 2, "Vivía junto al mar."));
        le.agregarPregunta(new Pregunta(PRUEBA, "¿Qué problema hubo?", "Llovió", "Mucha niebla", "Hacía calor", 1, 1, "La niebla tapaba la luz."));
        le.agregarPregunta(new Pregunta(PRUEBA, "¿Cómo lo resolvió Tomás?", "Gritó", "Se fue", "Tocó la campana", 2, 2, "El sonido guió a los botes."));
        contenidos.save(le);

        Contenido cn = contenido("Ciencias Naturales", "Unidad 1: La luz", "Ciencias físicas y químicas", "CN03 OA 08",
                "Distinguir fuentes naturales y artificiales de luz.",
                "Las fuentes naturales no las fabrican las personas (Sol, estrellas). "
                        + "Las artificiales sí (ampolleta, linterna).",
                "El fuego de una fogata es natural; la luz de un semáforo es artificial.",
                "Currículum Nacional (Mineduc) – elaboración propia", Estado.APROBADO, false);
        cn.agregarPregunta(new Pregunta(DESAFIO, "¿Cuál es una fuente natural?", "El Sol", "Una linterna", "Un celular", 0, 1, "Nadie fabricó el Sol."));
        cn.agregarPregunta(new Pregunta(PRUEBA, "¿Cuál es una fuente artificial?", "Una estrella", "Una ampolleta", "Un rayo", 1, 1, "La fabrican las personas."));
        contenidos.save(cn);

        Contenido hi = contenido("Historia", "Unidad 1: Ubicación espacial", "Geografía", "HI03 OA 06",
                "Ubicar lugares en una cuadrícula usando puntos cardinales.",
                "El Sol sale por el Este y se esconde por el Oeste. En una cuadrícula, "
                        + "la letra indica la columna y el número la fila.",
                "En la casilla B3 avanzo hasta la columna B y subo a la fila 3.",
                "Currículum Nacional (Mineduc) – elaboración propia", Estado.PENDIENTE, false);
        hi.agregarPregunta(new Pregunta(DESAFIO, "¿Por dónde sale el Sol?", "Este", "Oeste", "Sur", 0, 1, "Sale por el Este."));
        hi.agregarPregunta(new Pregunta(PRUEBA, "¿Qué es contrario al Norte?", "Este", "Sur", "Oeste", 1, 1, "Norte y Sur son opuestos."));
        contenidos.save(hi);
    }

    private static Contenido contenido(String asignatura, String unidad, String eje, String codigoOa, String objetivo,
                                       String explicacion, String ejemplo, String recurso, Estado estado, boolean asignado) {
        Contenido c = new Contenido();
        c.setAsignatura(asignatura);
        c.setUnidad(unidad);
        c.setEje(eje);
        c.setCodigoOa(codigoOa);
        c.setObjetivo(objetivo);
        c.setExplicacion(explicacion);
        c.setEjemplo(ejemplo);
        c.setRecursoReferencia(recurso);
        c.setEstado(estado);
        c.setAsignado(asignado);
        return c;
    }
}
