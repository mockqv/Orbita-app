package orbita.modelo;

/** Situação de uma viagem no catálogo. */
public enum StatusViagem {
    ABERTA,
    ENCERRADA;

    public static StatusViagem de(String valor) {
        return valor == null || valor.isBlank() ? null : valueOf(valor.trim().toUpperCase());
    }
}
