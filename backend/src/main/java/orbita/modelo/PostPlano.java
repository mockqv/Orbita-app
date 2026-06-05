package orbita.modelo;

/** Post de plano de amigos. Ação: "Entrar". */
public class PostPlano extends Post {

    public static final String ABERTO = "ABERTO";
    public static final String FECHADO = "FECHADO";

    private Integer idViagem;   // opcional
    private String status = ABERTO;
    private int participantes;  // contador derivado (PLANO_PARTICIPANTE)
    private String participantesNomes; // nomes dos envolvidos (derivado, p/ exibição)

    @Override
    public TipoPost getTipo() {
        return TipoPost.PLANO;
    }

    @Override
    public String acaoPrimaria() {
        return "Entrar";
    }

    public boolean estaAberto() {
        return ABERTO.equalsIgnoreCase(status);
    }

    public Integer getIdViagem() {
        return idViagem;
    }

    public void setIdViagem(Integer idViagem) {
        this.idViagem = idViagem;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getParticipantes() {
        return participantes;
    }

    public void setParticipantes(int participantes) {
        this.participantes = participantes;
    }

    public String getParticipantesNomes() {
        return participantesNomes;
    }

    public void setParticipantesNomes(String participantesNomes) {
        this.participantesNomes = participantesNomes;
    }
}
