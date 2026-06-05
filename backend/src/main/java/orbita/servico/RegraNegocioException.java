package orbita.servico;

/** Violação de uma regra de negócio (ex.: reserva sem credencial válida). */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
