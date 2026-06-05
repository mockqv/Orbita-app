package orbita.servico;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import orbita.modelo.Perfil;

/**
 * Companheiro de bordo: acompanha o viajante até o embarque, com tom por perfil.
 *
 * <p>Bem-estar (CLAUDE.md): as mensagens acolhem e incentivam, mas <b>não</b>
 * prometem cuidar de saúde mental nem substituem ajuda especializada — por isso
 * sempre acompanham canais de apoio real e a {@link #notaResponsabilidade()}.
 */
public class CompanheiroBordoService {

    private static final String[] MSG_LAZER = {
        "Faltam poucos sonos para você ver a Terra de longe. Aproveite cada detalhe! 🌍",
        "Sua maior aventura está chegando. Já imaginou a vista lá de cima?",
        "Prepare o olhar: o céu vai ficar pequeno perto do que você vai viver. ✨",
        "Conte os dias com um sorriso — a viagem dos seus sonhos se aproxima."
    };

    private static final String[] MSG_TRABALHO = {
        "Mais um dia de preparo concluído. Respire fundo: você está pronto para isso.",
        "Foco e calma caminham juntos. Cuide do corpo e da mente nesta reta final.",
        "Grandes missões pedem descanso de verdade. Reserve um tempo para você hoje.",
        "Você não está sozinho nesta preparação. Um passo de cada vez."
    };

    public long diasAteEmbarque(LocalDate partida) {
        if (partida == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), partida);
    }

    /** Mensagem do dia conforme o perfil (estável dentro do mesmo dia). */
    public String mensagemDoDia(Perfil perfil, long diasRestantes) {
        String[] banco = (perfil == Perfil.TRABALHO) ? MSG_TRABALHO : MSG_LAZER;
        int indice = (int) (Math.floorMod(LocalDate.now().toEpochDay(), banco.length));
        String base = banco[indice];
        if (diasRestantes <= 0) {
            return "É hoje! Bom voo e boa viagem. 🚀";
        }
        return base;
    }

    public List<String> checklistEmbarque(Perfil perfil) {
        if (perfil == Perfil.TRABALHO) {
            return List.of(
                "Exames e aptidão médica em dia",
                "Credencial profissional válida",
                "Briefing da missão revisado",
                "Descanso adequado nas 48h finais",
                "Contato de emergência confirmado");
        }
        return List.of(
            "Credencial de viagem ativa",
            "Bagagem dentro do limite",
            "Treinamento de segurança concluído",
            "Seguro de viagem confirmado",
            "Câmera carregada para a vista! 📷");
    }

    /** Canais de apoio real (sempre exibidos no perfil trabalho). */
    public List<String> canaisDeApoio() {
        return List.of(
            "CVV — Centro de Valorização da Vida: 188 (24h, ligação gratuita)",
            "CAPS — Centro de Atenção Psicossocial da sua região",
            "Equipe médica da missão: disponível pelo app a qualquer momento");
    }

    public String notaResponsabilidade() {
        return "O companheiro de bordo acolhe e incentiva, mas não substitui o "
             + "acompanhamento de profissionais de saúde. Se precisar, procure apoio especializado.";
    }
}
