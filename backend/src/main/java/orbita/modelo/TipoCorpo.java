package orbita.modelo;

/** Discriminador de {@link CorpoCeleste} (coluna CORPO_CELESTE.tipo). */
public enum TipoCorpo {
    PLANETA,
    SATELITE,
    ESTACAO;

    public static TipoCorpo de(String valor) {
        return valor == null || valor.isBlank() ? null : valueOf(valor.trim().toUpperCase());
    }
}
