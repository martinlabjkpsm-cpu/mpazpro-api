package cl.mpaz.contenidos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio de contenidos (objetivos de aprendizaje) y sus preguntas. Puerto 8080. */
@SpringBootApplication
public class ContenidosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContenidosApplication.class, args);
    }
}
