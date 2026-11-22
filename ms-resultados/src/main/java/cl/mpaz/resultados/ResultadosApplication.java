package cl.mpaz.resultados;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio de resultados: intentos de los estudiantes y sus respuestas. Puerto 8081. */
@SpringBootApplication
public class ResultadosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResultadosApplication.class, args);
    }
}
