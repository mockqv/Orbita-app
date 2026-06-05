package orbita.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import orbita.api.dto.Dto.ErroDTO;
import orbita.api.dto.Dto.ReservaBloqueadaDTO;
import orbita.api.dto.Dto.ReservaDTO;
import orbita.api.dto.Dto.ReservaReq;
import orbita.api.security.UsuarioPrincipal;
import orbita.dao.ViagemDAO;
import orbita.modelo.Reserva;
import orbita.modelo.Viagem;
import orbita.servico.MotivoReserva;
import orbita.servico.ReservaService;

/** Reservas: avaliação da regra de credencial e confirmação transacional. */
@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService = new ReservaService();
    private final ViagemDAO viagemDAO = new ViagemDAO();

    @GetMapping("/minhas")
    public List<ReservaDTO> minhas(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return reservaService.minhasViagens(usuario.id()).stream().map(ReservaDTO::de).toList();
    }

    /** Avalia (sem reservar) se o usuário pode reservar a viagem — alimenta o CTA. */
    @GetMapping("/avaliacao/{idViagem}")
    public ResponseEntity<?> avaliar(@PathVariable int idViagem,
                                     @AuthenticationPrincipal UsuarioPrincipal usuario) {
        Viagem v = viagemDAO.buscarPorId(idViagem).orElse(null);
        if (v == null) {
            return ResponseEntity.notFound().build();
        }
        MotivoReserva motivo = reservaService.avaliar(usuario.paraUsuario(), v);
        return ResponseEntity.ok(ReservaBloqueadaDTO.de(motivo));
    }

    @PostMapping
    public ResponseEntity<?> reservar(@Valid @RequestBody ReservaReq req,
                                      @AuthenticationPrincipal UsuarioPrincipal usuario) {
        Viagem v = viagemDAO.buscarPorId(req.idViagem()).orElse(null);
        if (v == null) {
            return ResponseEntity.status(404).body(new ErroDTO("Viagem não encontrada."));
        }
        MotivoReserva motivo = reservaService.avaliar(usuario.paraUsuario(), v);
        if (!motivo.liberada()) {
            // 409 com o motivo: a UI decide entre "Reservar" e "Regularizar credencial".
            return ResponseEntity.status(409).body(ReservaBloqueadaDTO.de(motivo));
        }
        Reserva r = reservaService.reservar(usuario.paraUsuario(), v);
        r.setViagem(v);
        return ResponseEntity.status(201).body(ReservaDTO.de(r));
    }
}
