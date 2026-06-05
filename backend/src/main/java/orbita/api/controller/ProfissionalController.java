package orbita.api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import orbita.api.dto.Dto.PostDTO;
import orbita.api.dto.Dto.ProfissionalDTO;
import orbita.api.security.UsuarioPrincipal;
import orbita.modelo.PostMissao;
import orbita.servico.FeedService;

/** Área profissional: selo de verificação e missões verificadas. */
@RestController
@RequestMapping("/api/profissional")
public class ProfissionalController {

    private final FeedService feed = new FeedService();

    @GetMapping
    public ProfissionalDTO painel(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        List<PostDTO> missoes = feed.feed().stream()
                .filter(p -> p instanceof PostMissao m && m.isVerificada())
                .map(p -> PostDTO.de(p, "Órbita · Missão verificada ✔", null, null))
                .toList();
        String selo = usuario.verificado() ? "VERIFICADO" : "PENDENTE";
        return new ProfissionalDTO(selo, usuario.verificado(), missoes);
    }

    @PostMapping("/verificacao")
    public Map<String, String> solicitarVerificacao() {
        return Map.of("mensagem", "Solicitação de selo enviada. Você será avisado após a análise.");
    }
}
