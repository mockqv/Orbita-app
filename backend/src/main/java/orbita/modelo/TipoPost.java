package orbita.modelo;

/** Discriminador de {@link Post} (coluna POST.tipo). */
public enum TipoPost {
    NOTICIA,
    MISSAO,
    PLANO;

    public static TipoPost de(String valor) {
        return valor == null || valor.isBlank() ? null : valueOf(valor.trim().toUpperCase());
    }
}
