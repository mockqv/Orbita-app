package orbita.api.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import orbita.api.dto.Dto.ComentarioDTO;
import orbita.api.dto.Dto.ComentarioReq;
import orbita.api.dto.Dto.PostDTO;
import orbita.api.security.UsuarioPrincipal;
import orbita.dao.UsuarioDAO;
import orbita.modelo.Post;
import orbita.servico.FeedService;

/** Feed: leitura polimórfica, curtidas, comentários e ações por tipo de post. */
@RestController
@RequestMapping("/api/posts")
public class FeedController {

    private final FeedService feed = new FeedService();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @GetMapping
    public List<PostDTO> feed(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        Map<Integer, String> cache = new HashMap<>();
        return feed.feed().stream()
                .map(p -> PostDTO.de(p, nomeAutor(p.getIdAutor(), cache),
                        usuario == null ? null : feed.curtiu(p.getId(), usuario.id()), null))
                .toList();
    }

    @GetMapping("/{id}")
    public PostDTO detalhe(@PathVariable int id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
        Post p = feed.detalhe(id);
        Boolean curtiu = usuario == null ? null : feed.curtiu(id, usuario.id());
        Boolean participando = (usuario == null) ? null : feed.participa(id, usuario.id());
        return PostDTO.de(p, nomeAutor(p.getIdAutor(), new HashMap<>()), curtiu, participando);
    }

    @GetMapping("/{id}/comentarios")
    public List<ComentarioDTO> comentarios(@PathVariable int id) {
        return feed.comentarios(id).stream().map(ComentarioDTO::de).toList();
    }

    @PostMapping("/{id}/comentarios")
    public ResponseEntity<ComentarioDTO> comentar(@PathVariable int id,
                                                  @Valid @RequestBody ComentarioReq req,
                                                  @AuthenticationPrincipal UsuarioPrincipal usuario) {
        var c = feed.comentar(id, usuario.id(), req.texto());
        c.setAutorNome(usuario.nome());
        return ResponseEntity.status(201).body(ComentarioDTO.de(c));
    }

    @PostMapping("/{id}/curtida")
    public Map<String, Boolean> curtir(@PathVariable int id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
        boolean curtiu = feed.alternarCurtida(id, usuario.id());
        return Map.of("curtiu", curtiu);
    }

    @DeleteMapping("/{id}/curtida")
    public Map<String, Boolean> descurtir(@PathVariable int id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
        // alternarCurtida garante o toggle; se já curtido, remove.
        if (feed.curtiu(id, usuario.id())) {
            feed.alternarCurtida(id, usuario.id());
        }
        return Map.of("curtiu", false);
    }

    @PostMapping("/{id}/entrar")
    public ResponseEntity<Void> entrarNoPlano(@PathVariable int id,
                                              @AuthenticationPrincipal UsuarioPrincipal usuario) {
        feed.entrarNoPlano(feed.detalhe(id), usuario.id());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/entrar")
    public ResponseEntity<Void> sairDoPlano(@PathVariable int id,
                                            @AuthenticationPrincipal UsuarioPrincipal usuario) {
        feed.sairDoPlano(feed.detalhe(id), usuario.id());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/bilhete")
    public Map<String, String> enviarBilhete(@PathVariable int id) {
        return Map.of("mensagem", "Bilhete enviado! A companhia avaliará sua candidatura.");
    }

    private String nomeAutor(Integer idAutor, Map<Integer, String> cache) {
        if (idAutor == null) {
            return "Órbita (sistema)";
        }
        return cache.computeIfAbsent(idAutor, id ->
                usuarioDAO.buscarPorId(id)
                        .map(u -> u.getNome() + (u.isVerificado() ? " ✔" : ""))
                        .orElse("usuário #" + id));
    }
}
