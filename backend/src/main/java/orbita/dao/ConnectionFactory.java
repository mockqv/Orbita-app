package orbita.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import orbita.config.Config;

/**
 * Fábrica de conexões JDBC com o Oracle. Lê as credenciais do {@link Config}
 * (variáveis de ambiente ou config/orbita.properties) — nunca embutidas no código.
 */
public final class ConnectionFactory {

    static {
        try {
            // Registra o driver (opcional em JDBC 4+, explícito por clareza/diagnóstico).
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                "Driver Oracle (ojdbc11) não encontrado no classpath. Rode 'mvn clean package'.");
        }
    }

    private ConnectionFactory() {
    }

    /** Abre uma nova conexão. Quem chama é responsável por fechá-la (try-with-resources). */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(Config.dbUrl(), Config.dbUser(), Config.dbPassword());
        } catch (SQLException e) {
            throw new DaoException(
                "Não foi possível conectar ao Oracle em " + Config.dbUrl()
                + ". Verifique se o banco está no ar e as credenciais em config/orbita.properties.", e);
        }
    }

    /** Testa a conectividade; retorna {@code true} se a conexão abre. */
    public static boolean testar() {
        try (Connection c = getConnection()) {
            return c != null && !c.isClosed();
        } catch (SQLException | RuntimeException e) {
            return false;
        }
    }
}
