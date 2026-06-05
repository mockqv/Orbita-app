package orbita.api.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import orbita.api.dto.Dto.CredencialDTO;
import orbita.api.dto.Dto.EmitirCredencialReq;
import orbita.api.dto.Dto.ErroDTO;
import orbita.api.security.UsuarioPrincipal;
import orbita.dao.CategoriaDAO;
import orbita.modelo.Categoria;
import orbita.modelo.Credencial;
import orbita.servico.CredencialService;

/** Credencial: emissão (com criptografia) e exibição mascarada. */
@RestController
@RequestMapping("/api/credencial")
public class CredencialController {

    private final CredencialService credenciais = new CredencialService();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    @GetMapping
    public ResponseEntity<?> minha(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return credenciais.doUsuario(usuario.id())
                .<ResponseEntity<?>>map(c -> ResponseEntity.ok(CredencialDTO.de(c)))
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(new ErroDTO("Você ainda não tem credencial.")));
    }

    @PostMapping
    public ResponseEntity<CredencialDTO> emitir(@Valid @RequestBody EmitirCredencialReq req,
                                                @AuthenticationPrincipal UsuarioPrincipal usuario) {
        List<Categoria> categorias = new ArrayList<>();
        for (Integer idCat : req.categorias()) {
            categoriaDAO.buscarPorId(idCat).ifPresent(categorias::add);
        }
        String codigo = "ORB-" + usuario.id() + "-" + LocalDate.now().getYear();
        Credencial c = credenciais.emitir(usuario.id(), codigo, req.profissional(),
                LocalDate.now().plusYears(2),
                req.documento(), req.aptidaoMedica(), req.contatoEmergencia(), categorias);
        return ResponseEntity.status(201).body(CredencialDTO.de(c));
    }
}
