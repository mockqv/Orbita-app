package orbita.servico;

/**
 * Resultado da avaliação da regra de reserva (regra imutável 2).
 * Indica se a reserva está liberada e, se não, por quê — e se o caminho
 * é "Regularizar credencial" (CTA da tela de detalhe da viagem).
 */
public enum MotivoReserva {

    LIBERADA("Reserva liberada.", false),
    SEM_VAGA("Viagem esgotada.", false),
    JA_RESERVADA("Você já tem reserva nesta viagem.", false),
    SEM_CREDENCIAL("Você ainda não tem credencial. Emita sua carteira espacial.", true),
    CREDENCIAL_INATIVA("Sua credencial não está ativa.", true),
    CREDENCIAL_VENCIDA("Sua credencial está vencida.", true),
    CATEGORIA_NAO_AUTORIZADA("Sua credencial não autoriza esta categoria de viagem.", true),
    EXIGE_PROFISSIONAL("Esta categoria exige credencial profissional válida.", true);

    private final String descricao;
    private final boolean regularizar;

    MotivoReserva(String descricao, boolean regularizar) {
        this.descricao = descricao;
        this.regularizar = regularizar;
    }

    public boolean liberada() {
        return this == LIBERADA;
    }

    /** Se verdadeiro, a UI mostra o CTA "Regularizar credencial". */
    public boolean exigeRegularizarCredencial() {
        return regularizar;
    }

    public String getDescricao() {
        return descricao;
    }
}
