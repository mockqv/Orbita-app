package orbita.servico;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import orbita.dao.CredencialDAO;
import orbita.modelo.Categoria;
import orbita.modelo.Credencial;
import orbita.modelo.StatusCredencial;

/**
 * Ciclo de vida da credencial e proteção dos dados sensíveis.
 *
 * <p>Na emissão, os campos sensíveis são <b>cifrados</b> via
 * {@link CriptografiaService} antes de ir ao banco (regra imutável 1).
 * Para a interface, este serviço só expõe versões <b>mascaradas</b>
 * (regra imutável 5) — a decifragem existe apenas para uso interno/auditado.
 */
public class CredencialService {

    /** Máscara exibida no lugar de qualquer dado sensível. */
    public static final String MASCARA = "•••• •••• ••••";

    private final CredencialDAO credencialDAO;
    private final CriptografiaService cripto;

    public CredencialService() {
        this(new CredencialDAO(), CriptografiaService.apartirDaConfig());
    }

    public CredencialService(CredencialDAO credencialDAO, CriptografiaService cripto) {
        this.credencialDAO = credencialDAO;
        this.cripto = cripto;
    }

    public Optional<Credencial> doUsuario(int idUsuario) {
        return credencialDAO.buscarPorUsuario(idUsuario);
    }

    /**
     * Emite (cria) uma credencial já ATIVA, cifrando os dados sensíveis e
     * registrando as categorias autorizadas.
     */
    public Credencial emitir(int idUsuario, String codigo, boolean profissional, LocalDate validade,
                             String documento, String aptidaoMedica, String contatoEmergencia,
                             List<Categoria> categorias) {
        if (validade == null || validade.isBefore(LocalDate.now())) {
            throw new RegraNegocioException("Validade da credencial deve ser futura.");
        }
        Credencial c = new Credencial();
        c.setIdUsuario(idUsuario);
        c.setCodigo(codigo);
        c.setProfissional(profissional);
        c.setValidade(validade);
        c.setStatus(StatusCredencial.ATIVA);
        // Nunca persistir texto puro: cifra antes de guardar.
        c.setDocIdentidadeCif(cripto.cifrar(documento));
        c.setAptidaoMedicaCif(cripto.cifrar(aptidaoMedica));
        c.setContatoEmergenciaCif(cripto.cifrar(contatoEmergencia));
        if (categorias != null) {
            c.getCategoriasAutorizadas().addAll(categorias);
        }
        credencialDAO.inserir(c);
        return c;
    }

    public void ativar(Credencial c) {
        credencialDAO.atualizarStatus(c.getId(), StatusCredencial.ATIVA);
        c.setStatus(StatusCredencial.ATIVA);
    }

    public void suspender(Credencial c) {
        credencialDAO.atualizarStatus(c.getId(), StatusCredencial.SUSPENSA);
        c.setStatus(StatusCredencial.SUSPENSA);
    }

    /** Rótulo de situação para a carteirinha (inclui "vencida" derivado). */
    public String situacao(Credencial c) {
        if (c.vencida()) {
            return "VENCIDA";
        }
        return c.getStatus().name();
    }

    /** Versão mascarada de um campo sensível, indicando se há dado protegido. */
    public String mascarar(String campoCifrado) {
        return campoCifrado == null || campoCifrado.isBlank()
                ? "— não informado —"
                : MASCARA + "  (protegido • AES-GCM)";
    }

    /**
     * Decifra um campo sensível. <b>Uso interno/auditado</b> — a interface
     * mantém os dados mascarados (regra imutável 5). Disponível para testes
     * que comprovam o ciclo cifrar→decifrar.
     */
    public String revelar(String campoCifrado) {
        return cripto.decifrar(campoCifrado);
    }
}
