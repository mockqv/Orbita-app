package orbita.servico;

/** Erro nas operações de segurança (criptografia/hash). */
public class SegurancaException extends RuntimeException {

    public SegurancaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public SegurancaException(String mensagem) {
        super(mensagem);
    }
}
