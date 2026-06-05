package orbita.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import orbita.api.dto.Dto.ErroDTO;
import orbita.api.dto.Dto.LoginReq;
import orbita.api.dto.Dto.RegistrarReq;
import orbita.api.dto.Dto.SessaoDTO;
import orbita.api.dto.Dto.UsuarioDTO;
import orbita.api.security.JwtService;
import orbita.modelo.Usuario;
import orbita.servico.AutenticacaoService;

/** Login e cadastro. Emite o JWT usado na persistência de sessão. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticacaoService autenticacao = new AutenticacaoService();
    private final JwtService jwt;

    public AuthController(JwtService jwt) {
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginReq req) {
        return autenticacao.autenticar(req.email(), req.senha())
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(
                        new SessaoDTO(jwt.gerarToken(u), UsuarioDTO.de(u))))
                .orElseGet(() -> ResponseEntity.status(401)
                        .body(new ErroDTO("E-mail ou senha inválidos.")));
    }

    @PostMapping("/registrar")
    public ResponseEntity<SessaoDTO> registrar(@Valid @RequestBody RegistrarReq req) {
        Usuario u = autenticacao.registrar(req.nome(), req.email(), req.senha(), req.perfil());
        return ResponseEntity.status(201).body(new SessaoDTO(jwt.gerarToken(u), UsuarioDTO.de(u)));
    }
}
