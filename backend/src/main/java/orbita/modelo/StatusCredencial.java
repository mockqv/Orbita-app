package orbita.modelo;

/** Situação da credencial. "Vencida" é derivado da validade, não é status próprio. */
public enum StatusCredencial {
    ATIVA,
    PENDENTE,
    SUSPENSA;

    public static StatusCredencial de(String valor) {
        return valor == null || valor.isBlank() ? null : valueOf(valor.trim().toUpperCase());
    }
}
