package orbita.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Configuração central da aplicação.
 *
 * <p>Fonte das credenciais (regra imutável 6 — segredos fora do código):
 * <ol>
 *   <li>Variável de ambiente (prioridade), ex.: {@code ORBITA_DB_URL};</li>
 *   <li>Arquivo {@code config/orbita.properties} (no .gitignore);</li>
 *   <li>Recurso de classpath {@code /orbita.properties} (fallback p/ testes).</li>
 * </ol>
 * Nenhum segredo é embutido no código-fonte.
 */
public final class Config {

    private static final Properties PROPS = new Properties();

    static {
        carregarArquivo(Path.of("config", "orbita.properties"));
        if (PROPS.isEmpty()) {
            carregarClasspath("/orbita.properties");
        }
    }

    private Config() {
    }

    private static void carregarArquivo(Path caminho) {
        if (Files.isReadable(caminho)) {
            try (InputStream in = Files.newInputStream(caminho)) {
                PROPS.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Falha ao ler " + caminho, e);
            }
        }
    }

    private static void carregarClasspath(String recurso) {
        try (InputStream in = Config.class.getResourceAsStream(recurso)) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao ler recurso " + recurso, e);
        }
    }

    /** Converte {@code orbita.db.url} em {@code ORBITA_DB_URL}. */
    private static String nomeEnv(String chave) {
        return chave.toUpperCase().replace('.', '_');
    }

    /** Valor da chave, ou {@code padrao} se ausente. Env tem prioridade. */
    public static String get(String chave, String padrao) {
        String env = System.getenv(nomeEnv(chave));
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String prop = PROPS.getProperty(chave);
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        return padrao;
    }

    /** Valor obrigatório; lança erro claro se não estiver configurado. */
    public static String obrigatorio(String chave) {
        String valor = get(chave, null);
        if (valor == null) {
            throw new IllegalStateException(
                "Configuração ausente: '" + chave + "'. Defina a variável de ambiente "
                + nomeEnv(chave) + " ou a chave em config/orbita.properties "
                + "(use config/orbita.properties.example como base).");
        }
        return valor;
    }

    // ---- Atalhos tipados ----

    public static String dbUrl() {
        return obrigatorio("orbita.db.url");
    }

    public static String dbUser() {
        return obrigatorio("orbita.db.user");
    }

    public static String dbPassword() {
        return obrigatorio("orbita.db.password");
    }

    public static String cryptoKey() {
        return obrigatorio("orbita.crypto.key");
    }

    public static Path storageDir() {
        return Path.of(get("orbita.storage.dir", "storage"));
    }
}
