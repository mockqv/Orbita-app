package orbita.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import orbita.api.dto.Dto.UsuarioDTO;
import orbita.api.security.UsuarioPrincipal;
import orbita.dao.AmizadeDAO;
import orbita.dao.UsuarioDAO;

/** Perfil do usuário logado: dados atuais e rede de amigos. */
@RestController
@RequestMapping("/api")
public class PerfilController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final AmizadeDAO amizadeDAO = new AmizadeDAO();

    /** Sessão atual: revalida o token e devolve os dados frescos do banco. */
    @GetMapping("/me")
    public ResponseEntity<UsuarioDTO> me(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return usuarioDAO.buscarPorId(usuario.id())
                .map(u -> ResponseEntity.ok(UsuarioDTO.de(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/perfil/amigos")
    public List<UsuarioDTO> amigos(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return amizadeDAO.listarAmigos(usuario.id()).stream().map(UsuarioDTO::de).toList();
    }

    @GetMapping("/perfil/amigos-viajando")
    public List<UsuarioDTO> amigosViajando(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return amizadeDAO.listarAmigosViajando(usuario.id()).stream().map(UsuarioDTO::de).toList();
    }
}
