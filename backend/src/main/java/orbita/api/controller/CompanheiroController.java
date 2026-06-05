package orbita.api.controller;

import java.time.LocalDate;
import java.util.Comparator;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import orbita.api.dto.Dto.CompanheiroDTO;
import orbita.api.dto.Dto.ViagemDTO;
import orbita.api.security.UsuarioPrincipal;
import orbita.modelo.Reserva;
import orbita.modelo.Viagem;
import orbita.servico.CompanheiroBordoService;
import orbita.servico.ReservaService;

/** Companheiro de bordo: contagem até o embarque, mensagem do dia e apoio real. */
@RestController
@RequestMapping("/api/companheiro")
public class CompanheiroController {

    private final CompanheiroBordoService companheiro = new CompanheiroBordoService();
    private final ReservaService reservaService = new ReservaService();

    @GetMapping
    public CompanheiroDTO acompanhar(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        LocalDate hoje = LocalDate.now();
        Viagem proxima = reservaService.minhasViagens(usuario.id()).stream()
                .map(Reserva::getViagem)
                .filter(v -> v != null && v.getDataPartida() != null && !v.getDataPartida().isBefore(hoje))
                .min(Comparator.comparing(Viagem::getDataPartida))
                .orElse(null);

        long dias = proxima == null ? 0 : companheiro.diasAteEmbarque(proxima.getDataPartida());
        return new CompanheiroDTO(
                dias,
                proxima == null ? null : ViagemDTO.de(proxima),
                companheiro.mensagemDoDia(usuario.perfil(), dias),
                companheiro.checklistEmbarque(usuario.perfil()),
                companheiro.canaisDeApoio(),
                companheiro.notaResponsabilidade());
    }
}
