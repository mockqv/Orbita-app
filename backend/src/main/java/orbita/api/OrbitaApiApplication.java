package orbita.api;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API REST da Órbita (Spring Boot).
 *
 * <p>Reaproveita integralmente as camadas {@code orbita.servico} e
 * {@code orbita.dao} já existentes; aqui só adicionamos a casca web
 * (controllers, segurança JWT, CORS e DTOs).
 *
 * <p>O modo console continua disponível por {@code orbita.Main}
 * (via {@code mvn exec:java}).
 */
@SpringBootApplication
public class OrbitaApiApplication {

    public static void main(String[] args) {
        // Silencia o log verboso (INFO) do driver Oracle (java.util.logging).
        Logger.getLogger("oracle").setLevel(Level.WARNING);
        SpringApplication.run(OrbitaApiApplication.class, args);
    }
}
