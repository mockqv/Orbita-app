package orbita;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import orbita.dao.ConnectionFactory;
import orbita.ui.OrbitaApp;

/** Ponto de entrada da Órbita (aplicação de console). */
public class Main {

    public static void main(String[] args) {
        // Garante saída em UTF-8 (acentos e ícones) em consoles modernos.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        System.out.println("Órbita — conectando ao Oracle...");

        if (!ConnectionFactory.testar()) {
            System.err.println();
            System.err.println("Não foi possível conectar ao banco.");
            System.err.println("Checklist:");
            System.err.println("  1) Oracle XE no ar e ouvindo (ex.: localhost:1521/XEPDB1).");
            System.err.println("  2) Copie config/orbita.properties.example para config/orbita.properties");
            System.err.println("     e preencha url, usuário, senha e a chave de criptografia.");
            System.err.println("  3) Rode o esquema: @src/main/resources/db/ddl.sql e @.../seed.sql");
            System.err.println("  4) Gere a chave AES: mvn -q exec:java -Dexec.mainClass=orbita.config.GerarChave");
            System.exit(1);
        }

        System.out.println("Conectado. ✅");
        new OrbitaApp().run();
    }
}
