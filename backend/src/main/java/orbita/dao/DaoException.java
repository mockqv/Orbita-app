package orbita.dao;

/**
 * Erro de acesso a dados. Envolve {@link java.sql.SQLException} para que as
 * camadas de serviço e UI não precisem tratar SQL diretamente.
 */
public class DaoException extends RuntimeException {

    public DaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public DaoException(String mensagem) {
        super(mensagem);
    }
}
