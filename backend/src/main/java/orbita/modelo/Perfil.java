package orbita.modelo;

/** Perfil do viajante: define tom das mensagens e pacotes em destaque. */
public enum Perfil {
    LAZER("Viajante de lazer"),
    TRABALHO("Viajante a trabalho");

    private final String rotulo;

    Perfil(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    /** Converte com tolerância a nulo/caixa; retorna {@code null} se vazio. */
    public static Perfil de(String valor) {
        return valor == null || valor.isBlank() ? null : valueOf(valor.trim().toUpperCase());
    }
}
