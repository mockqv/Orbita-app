package orbita.servico;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import orbita.dao.AmizadeDAO;
import orbita.dao.CategoriaDAO;
import orbita.dao.PlanoParticipanteDAO;
import orbita.dao.PostDAO;
import orbita.dao.UsuarioDAO;
import orbita.dao.ViagemDAO;
import orbita.modelo.Amizade;
import orbita.modelo.Categoria;
import orbita.modelo.PlanoParticipante;
import orbita.modelo.Perfil;
import orbita.modelo.PostPlano;
import orbita.modelo.Usuario;
import orbita.modelo.Viagem;

/**
 * Popula usuários, credenciais (com criptografia), amizades, uma reserva e um
 * plano de amigos — tudo pela camada de serviço, para que senhas virem hash e
 * os campos sensíveis sejam cifrados (regras imutáveis 1 e 5).
 *
 * <p>Rode depois do seed.sql. É idempotente: se o usuário demo já existir,
 * não duplica nada.
 */
public class SeedDemo {

    public static final String SENHA_DEMO = "orbita123";

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final ViagemDAO viagemDAO = new ViagemDAO();
    private final PostDAO postDAO = new PostDAO();
    private final AmizadeDAO amizadeDAO = new AmizadeDAO();
    private final PlanoParticipanteDAO participanteDAO = new PlanoParticipanteDAO();

    private final AutenticacaoService autenticacao = new AutenticacaoService();
    private final CredencialService credenciais = new CredencialService();
    private final ReservaService reservas = new ReservaService();

    public String popular() {
        if (usuarioDAO.existeEmail("ana@orbita.app")) {
            return "Dados de demonstração já existem (nada a fazer).";
        }

        Map<String, Categoria> cat = new LinkedHashMap<>();
        for (Categoria c : categoriaDAO.listar()) {
            cat.put(c.getNome(), c);
        }
        if (cat.isEmpty()) {
            throw new RegraNegocioException(
                "Catálogo vazio. Rode o seed.sql antes de popular a demonstração.");
        }
        LocalDate validade = LocalDate.now().plusYears(2);

        // ---- Ana (lazer): autorizada em Suborbital, Orbital e Lunar ----
        Usuario ana = autenticacao.registrar("Ana Lima", "ana@orbita.app", SENHA_DEMO, Perfil.LAZER);
        credenciais.emitir(ana.getId(), "ORB-ANA-2026", false, validade,
                "RG 12.345.678-9", "Apta — checkup 2026", "Marina Lima (mãe) +55 11 90000-0000",
                List.of(cat.get("Suborbital"), cat.get("Orbital"), cat.get("Lunar")));

        // ---- Bruno (trabalho, verificado): profissional, todas as categorias ----
        Usuario bruno = autenticacao.registrar("Bruno Souza", "bruno@orbita.app", SENHA_DEMO, Perfil.TRABALHO);
        bruno.setVerificado(true);
        usuarioDAO.atualizar(bruno);
        credenciais.emitir(bruno.getId(), "ORB-BRU-PRO-2026", true, validade,
                "Passaporte BR998877", "Apto — exame de altitude OK", "Equipe RedHorizon +55 11 91111-1111",
                List.of(cat.get("Suborbital"), cat.get("Orbital"), cat.get("Lunar"), cat.get("Interplanetária")));

        // ---- Clara (lazer): só Suborbital (demonstra bloqueio de categoria) ----
        Usuario clara = autenticacao.registrar("Clara Dias", "clara@orbita.app", SENHA_DEMO, Perfil.LAZER);
        credenciais.emitir(clara.getId(), "ORB-CLA-2026", false, validade,
                "RG 98.765.432-1", "Apta — checkup 2026", "Pedro Dias (irmão) +55 11 92222-2222",
                List.of(cat.get("Suborbital")));

        // ---- Amizades (aceitas) ----
        amizadeDAO.inserir(new Amizade(ana.getId(), bruno.getId(), Amizade.ACEITO));
        amizadeDAO.inserir(new Amizade(ana.getId(), clara.getId(), Amizade.ACEITO));

        // ---- Reservas (passam pela regra de credencial) ----
        Viagem lua = viagemDAO.buscarPorId(1).orElseThrow();   // Lunar
        Viagem marte = viagemDAO.buscarPorId(2).orElseThrow(); // Interplanetária
        reservas.reservar(ana, lua);     // Ana autorizada em Lunar
        reservas.reservar(bruno, marte); // Bruno profissional, Interplanetária

        // ---- Plano de amigos (Ana organiza, apontando para a viagem da Lua) ----
        PostPlano plano = new PostPlano();
        plano.setTitulo("Vamos juntos ver a Terra da Lua?");
        plano.setTexto("Montando um grupo para a viagem lunar de setembro. Bora?");
        plano.setIdCorpo(lua.getIdCorpo());
        plano.setIdViagem(lua.getId());
        plano.setStatus(PostPlano.ABERTO);
        int idPlano = postDAO.inserirPlano(plano, ana.getId());
        participanteDAO.entrar(idPlano, ana.getId(), PlanoParticipante.ORGANIZADOR);

        return """
                Demonstração criada com sucesso!
                Contas (senha de todas: %s):
                  • ana@orbita.app    — lazer, credencial ativa (Suborbital/Orbital/Lunar)
                  • bruno@orbita.app  — trabalho, verificado, credencial profissional (todas)
                  • clara@orbita.app  — lazer, credencial só de Suborbital (demonstra bloqueio)
                """.formatted(SENHA_DEMO);
    }
}
