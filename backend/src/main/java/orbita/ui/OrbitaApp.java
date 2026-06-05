package orbita.ui;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import orbita.dao.AmizadeDAO;
import orbita.dao.CategoriaDAO;
import orbita.dao.UsuarioDAO;
import orbita.dao.ViagemDAO;
import orbita.modelo.Categoria;
import orbita.modelo.Comentario;
import orbita.modelo.CorpoCeleste;
import orbita.modelo.Credencial;
import orbita.modelo.Perfil;
import orbita.modelo.PlanoParticipante;
import orbita.modelo.Post;
import orbita.modelo.PostMissao;
import orbita.modelo.PostNoticia;
import orbita.modelo.PostPlano;
import orbita.modelo.Reserva;
import orbita.modelo.Usuario;
import orbita.modelo.Viagem;
import orbita.servico.AutenticacaoService;
import orbita.servico.CompanheiroBordoService;
import orbita.servico.CredencialService;
import orbita.servico.FeedService;
import orbita.servico.MotivoReserva;
import orbita.servico.RegraNegocioException;
import orbita.servico.ReservaService;
import orbita.servico.SeedDemo;

/**
 * Interface de console da Órbita. Cada método de tela corresponde a uma das
 * telas da especificação (feed, viagens, profissional, credencial, companheiro
 * de bordo e perfil).
 */
public class OrbitaApp {

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Console io = new Console();

    private final AutenticacaoService autenticacao = new AutenticacaoService();
    private final FeedService feedService = new FeedService();
    private final ReservaService reservaService = new ReservaService();
    private final CredencialService credencialService = new CredencialService();
    private final CompanheiroBordoService companheiro = new CompanheiroBordoService();

    private final ViagemDAO viagemDAO = new ViagemDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final AmizadeDAO amizadeDAO = new AmizadeDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private Usuario atual;
    private boolean compartilharViagens = false; // privacidade opt-in (sessão)

    // ============================ Ciclo principal ============================

    public void run() {
        io.titulo("ÓRBITA · viagens espaciais");
        io.info("Rede social + agência de viagens · perfis: lazer e trabalho");
        boolean sair = false;
        while (!sair) {
            if (atual == null) {
                sair = menuInicial();
            } else {
                menuPrincipal();
            }
        }
        io.print("\nAté a próxima órbita! 🚀");
    }

    /** @return true se o usuário escolheu encerrar o programa. */
    private boolean menuInicial() {
        io.secao("Início de sessão");
        io.print(" 1) Entrar");
        io.print(" 2) Criar conta");
        io.print(" 3) Popular dados de demonstração");
        io.print(" 0) Sair");
        int op = io.inteiro("Opção: ", 0, 3);
        switch (op) {
            case 1 -> fazerLogin();
            case 2 -> criarConta();
            case 3 -> popularDemo();
            case 0 -> {
                return true;
            }
            default -> { }
        }
        return false;
    }

    private void menuPrincipal() {
        io.secao("Olá, " + atual.getNome() + " · " + atual.getPerfil().getRotulo()
                + (atual.isVerificado() ? " ✔" : ""));
        io.print(" 1) Início (Feed)");
        io.print(" 2) Viagens");
        io.print(" 3) Profissional");
        io.print(" 4) Credencial");
        io.print(" 5) Companheiro de bordo");
        io.print(" 6) Perfil");
        io.print(" 9) Trocar de conta");
        io.print(" 0) Sair");
        int op = io.inteiro("Opção: ", 0, 9);
        switch (op) {
            case 1 -> telaFeed();
            case 2 -> telaViagens();
            case 3 -> telaProfissional();
            case 4 -> telaCredencial();
            case 5 -> telaCompanheiro();
            case 6 -> telaPerfil();
            case 9 -> atual = null;
            case 0 -> {
                atual = null;
                System.exit(0);
            }
            default -> { }
        }
    }

    // ============================ Login / conta ============================

    private void fazerLogin() {
        io.secao("Entrar");
        String email = io.texto("E-mail: ");
        String senha = io.senha("Senha: ");
        try {
            Optional<Usuario> u = autenticacao.autenticar(email, senha);
            if (u.isPresent()) {
                atual = u.get();
                io.sucesso("Bem-vindo(a), " + atual.getNome() + "!");
            } else {
                io.erro("E-mail ou senha incorretos.");
            }
        } catch (RuntimeException e) {
            io.erro(e.getMessage());
        }
        io.pausar();
    }

    private void criarConta() {
        io.secao("Criar conta");
        try {
            String nome = io.texto("Nome: ");
            String email = io.texto("E-mail: ");
            String senha = io.senha("Senha (mín. 6): ");
            io.print("Perfil:  1) Lazer   2) Trabalho");
            Perfil perfil = io.inteiro("Escolha: ", 1, 2) == 1 ? Perfil.LAZER : Perfil.TRABALHO;
            atual = autenticacao.registrar(nome, email, senha, perfil);
            io.sucesso("Conta criada! Você já está logado, " + atual.getNome() + ".");
        } catch (RegraNegocioException e) {
            io.erro(e.getMessage());
        } catch (RuntimeException e) {
            io.erro("Não foi possível criar a conta: " + e.getMessage());
        }
        io.pausar();
    }

    private void popularDemo() {
        io.secao("Dados de demonstração");
        try {
            io.info(new SeedDemo().popular());
        } catch (RuntimeException e) {
            io.erro(e.getMessage());
        }
        io.pausar();
    }

    // ============================ Feed ============================

    private void telaFeed() {
        io.titulo("Início · Feed");
        List<Post> posts = feedService.feed();
        if (posts.isEmpty()) {
            io.aviso("Feed vazio. Siga amigos ou explore viagens para começar.");
            io.pausar();
            return;
        }
        for (Post p : posts) {
            imprimirCard(p);
        }
        mostrarTrilho();
        io.vazio();
        int id = io.inteiro("Nº do post para abrir (0 volta): ", 0, maiorIdPost(posts));
        if (id != 0) {
            feedService.feed().stream().filter(p -> p.getId() == id).findFirst()
                    .ifPresentOrElse(this::abrirPost, () -> io.erro("Post não encontrado."));
        }
    }

    private void imprimirCard(Post p) {
        io.linha();
        String selo = (p instanceof PostMissao m && m.isVerificada()) ? " ✔ verificada" : "";
        io.print("[" + p.getId() + "] " + p.getTipo() + " · " + nomeAutor(p.getIdAutor()) + selo);
        io.print("    " + p.getTitulo());
        if (p.getTexto() != null) {
            io.print("    " + p.getTexto());
        }
        io.print("    🤍 " + p.getCurtidas() + "   💬 " + p.getComentarios()
                + "      [ " + p.acaoPrimaria() + " ]");
    }

    private void abrirPost(Post p) {
        io.titulo("Post · " + p.getTipo());
        io.print(p.getTitulo());
        io.info("por " + nomeAutor(p.getIdAutor()));
        if (p.getTexto() != null) {
            io.print(p.getTexto());
        }
        // Detalhes específicos do subtipo (polimorfismo de dados)
        if (p instanceof PostNoticia n) {
            io.info("Fonte: " + valor(n.getFonte()) + "   " + valor(n.getUrl()));
            io.info("Editoria: " + valor(n.getCategoriaNoticia()));
        } else if (p instanceof PostMissao m) {
            io.info("Vagas: " + m.getVagas() + (m.isVerificada() ? "   selo: verificada ✔" : ""));
            if (m.getIdViagem() != null) {
                viagemDAO.buscarPorId(m.getIdViagem())
                        .ifPresent(v -> io.info("Viagem ligada: " + descricaoViagem(v)));
            }
        } else if (p instanceof PostPlano pl) {
            io.info("Plano " + pl.getStatus() + " · participantes: " + pl.getParticipantes());
            for (PlanoParticipante pp : feedService.participantes(pl.getId())) {
                io.info("  - " + pp.getUsuarioNome() + " (" + pp.getPapel() + ")");
            }
        }

        io.secao("Comentários");
        List<Comentario> coments = feedService.comentarios(p.getId());
        if (coments.isEmpty()) {
            io.info("Seja o primeiro a comentar.");
        } else {
            for (Comentario c : coments) {
                io.info(c.getAutorNome() + ": " + c.getTexto());
            }
        }

        io.secao("Ações");
        io.print(" 1) " + p.acaoPrimaria() + "   2) Curtir/descurtir   3) Comentar   0) Voltar");
        int op = io.inteiro("Opção: ", 0, 3);
        switch (op) {
            case 1 -> acaoPrimariaPost(p);
            case 2 -> {
                boolean curtiu = feedService.alternarCurtida(p.getId(), atual.getId());
                io.sucesso(curtiu ? "Você curtiu." : "Curtida removida.");
            }
            case 3 -> {
                String texto = io.texto("Seu comentário: ");
                try {
                    feedService.comentar(p.getId(), atual.getId(), texto);
                    io.sucesso("Comentário publicado.");
                } catch (RegraNegocioException e) {
                    io.erro(e.getMessage());
                }
            }
            default -> { }
        }
        io.pausar();
    }

    private void acaoPrimariaPost(Post p) {
        if (p instanceof PostNoticia n) {
            io.info("Abrindo notícia: " + valor(n.getUrl()));
        } else if (p instanceof PostMissao) {
            io.sucesso("Bilhete enviado! A companhia avaliará sua candidatura.");
        } else if (p instanceof PostPlano pl) {
            try {
                feedService.entrarNoPlano(pl, atual.getId());
                io.sucesso("Você entrou no plano!");
            } catch (RegraNegocioException e) {
                io.erro(e.getMessage());
            }
        }
    }

    private void mostrarTrilho() {
        io.secao("Amigos viajando");
        List<Usuario> viajando = amizadeDAO.listarAmigosViajando(atual.getId());
        if (viajando.isEmpty()) {
            io.info("Nenhum amigo com viagem confirmada por enquanto.");
        } else {
            viajando.forEach(u -> io.info("• " + u.getNome() + (u.isVerificado() ? " ✔" : "")));
        }
    }

    // ============================ Viagens ============================

    private void telaViagens() {
        io.titulo("Viagens");
        io.print(" 1) Explorar   2) Minhas viagens   0) Voltar");
        int op = io.inteiro("Opção: ", 0, 2);
        if (op == 1) {
            explorarViagens();
        } else if (op == 2) {
            minhasViagens();
        }
    }

    private void explorarViagens() {
        io.secao("Explorar · filtro por categoria");
        List<Categoria> categorias = categoriaDAO.listar();
        io.print(" 0) Todas");
        for (Categoria c : categorias) {
            io.print(" " + c.getId() + ") " + c.getNome()
                    + (c.isExigeProfissional() ? " (profissional)" : ""));
        }
        int filtro = io.inteiro("Categoria: ", 0, categorias.size());
        List<Viagem> viagens = (filtro == 0) ? viagemDAO.listar() : viagemDAO.listarPorCategoria(filtro);

        if (viagens.isEmpty()) {
            io.aviso("Nenhuma viagem para esse filtro.");
            io.pausar();
            return;
        }
        for (Viagem v : viagens) {
            io.linha();
            io.print("[" + v.getId() + "] " + descricaoViagem(v));
            io.info(MOEDA.format(v.getPreco()) + " · " + v.getVagasDisponiveis() + " vaga(s) · "
                    + v.getStatus() + (v.temVaga() ? "" : "  (indisponível)"));
        }
        io.vazio();
        int id = io.inteiro("Nº da viagem para abrir (0 volta): ", 0, maiorIdViagem(viagens));
        if (id != 0) {
            viagemDAO.buscarPorId(id).ifPresentOrElse(this::abrirViagem,
                    () -> io.erro("Viagem não encontrada."));
        }
    }

    private void abrirViagem(Viagem v) {
        CorpoCeleste corpo = v.getCorpo();
        io.titulo("Viagem para " + corpo.getNome());

        io.secao("Ficha do destino");
        io.info("Tipo: " + corpo.classificacao());
        io.info(String.format(Locale.US, "Gravidade: %.2f m/s²  (%.2f× a da Terra)",
                corpo.getGravidade(), corpo.gravidadeRelativaTerra()));
        io.info("Distância: " + String.format(Locale.US, "%,d", corpo.getDistanciaKm()) + " km");
        io.info(String.format(Locale.US, "Temperatura média: %.0f °C", corpo.getTempMediaC()));
        io.info(String.format(Locale.US, "Duração do dia: %.1f h", corpo.getDuracaoDiaH()));
        if (corpo.getDescricao() != null) {
            io.info(corpo.getDescricao());
        }

        io.secao("Detalhes da viagem");
        io.info("Companhia: " + v.getCompanhia());
        io.info("Categoria: " + v.getCategoria());
        io.info("Perfil: " + v.getTipo() + " · Partida: " + DATA.format(v.getDataPartida())
                + " · Duração: " + v.getDuracaoDias() + " dia(s)");
        io.info("Preço: " + MOEDA.format(v.getPreco()) + " · Vagas: " + v.getVagasDisponiveis()
                + "/" + v.getVagasTotal());

        io.secao("Reserva");
        MotivoReserva motivo = reservaService.avaliar(atual, v);
        if (motivo.liberada()) {
            if (io.simNao("Confirmar reserva por " + MOEDA.format(v.getPreco()) + "?")) {
                try {
                    reservaService.reservar(atual, v);
                    io.sucesso("Reserva confirmada! Veja em 'Minhas viagens'.");
                } catch (RegraNegocioException e) {
                    io.erro(e.getMessage());
                }
            }
        } else {
            io.aviso(motivo.getDescricao());
            if (motivo.exigeRegularizarCredencial()) {
                io.print("    [ Regularizar credencial ]");
                if (io.simNao("Ir para a credencial agora?")) {
                    telaCredencial();
                }
            }
        }
        io.pausar();
    }

    private void minhasViagens() {
        io.secao("Minhas viagens");
        List<Reserva> reservas = reservaService.minhasViagens(atual.getId());
        if (reservas.isEmpty()) {
            io.aviso("Você ainda não tem viagens reservadas. Explore o catálogo!");
        } else {
            for (Reserva r : reservas) {
                String desc = r.getViagem() != null ? descricaoViagem(r.getViagem()) : "viagem #" + r.getIdViagem();
                io.info("• " + desc + " — " + r.getStatus()
                        + " (reservado em " + DATA.format(r.getDataReserva()) + ")");
            }
        }
        io.pausar();
    }

    // ============================ Profissional ============================

    private void telaProfissional() {
        io.titulo("Profissional · missões verificadas");
        io.secao("Seu selo profissional");
        Optional<Credencial> cred = credencialService.doUsuario(atual.getId());
        boolean profissional = cred.map(Credencial::isProfissional).orElse(false);
        if (atual.isVerificado() && profissional) {
            io.sucesso("Selo profissional: APROVADO ✔");
        } else if (profissional) {
            io.info("Credencial profissional emitida; selo de perfil pendente de verificação.");
        } else {
            io.info("Selo profissional: não solicitado.");
            if (io.simNao("Solicitar verificação?")) {
                io.sucesso("Solicitação enviada. Você será avisado após a análise.");
            }
        }

        io.secao("Missões verificadas");
        List<Post> missoes = feedService.feed().stream()
                .filter(p -> p instanceof PostMissao m && m.isVerificada())
                .toList();
        if (missoes.isEmpty()) {
            io.info("Nenhuma missão verificada disponível.");
        } else {
            for (Post p : missoes) {
                PostMissao m = (PostMissao) p;
                io.linha();
                io.print("[" + m.getId() + "] " + m.getTitulo() + "  ✔");
                io.info("Vagas: " + m.getVagas() + " · " + valor(m.getTexto()));
            }
            io.vazio();
            int id = io.inteiro("Nº da missão p/ candidatar-se (0 volta): ", 0, maiorIdPost(missoes));
            if (id != 0) {
                io.sucesso("Candidatura (bilhete) enviada para a missão " + id + ".");
            }
        }
        io.pausar();
    }

    // ============================ Credencial ============================

    private void telaCredencial() {
        io.titulo("Credencial · carteira espacial");
        Optional<Credencial> oc = credencialService.doUsuario(atual.getId());
        if (oc.isEmpty()) {
            io.aviso("Você ainda não tem credencial.");
            if (io.simNao("Emitir credencial agora?")) {
                emitirCredencialInterativo();
            }
            io.pausar();
            return;
        }
        Credencial c = oc.get();
        imprimirCarteirinha(c);

        io.secao("Dados protegidos (sempre mascarados)");
        io.info("Documento de identidade: " + credencialService.mascarar(c.getDocIdentidadeCif()));
        io.info("Aptidão médica: " + credencialService.mascarar(c.getAptidaoMedicaCif()));
        io.info("Contato de emergência: " + credencialService.mascarar(c.getContatoEmergenciaCif()));

        io.vazio();
        io.print(" 1) Sobre a carteira   0) Voltar");
        if (io.inteiro("Opção: ", 0, 1) == 1) {
            sobreACarteira();
        }
    }

    private void imprimirCarteirinha(Credencial c) {
        io.print("╔══════════════════════════════════════════════╗");
        io.print("║  ÓRBITA · CREDENCIAL DE VIAGEM                ║");
        io.print("║  " + pad("Titular: " + atual.getNome(), 44) + "║");
        io.print("║  " + pad("Código: " + c.getCodigo(), 44) + "║");
        io.print("║  " + pad("Situação: " + credencialService.situacao(c)
                + (c.isProfissional() ? "  · PROFISSIONAL ✔" : ""), 44) + "║");
        io.print("║  " + pad("Validade: " + DATA.format(c.getValidade()), 44) + "║");
        String cats = c.getCategoriasAutorizadas().isEmpty() ? "—"
                : String.join(", ", c.getCategoriasAutorizadas().stream().map(Categoria::getNome).toList());
        io.print("║  " + pad("Categorias: " + cats, 44) + "║");
        io.print("╚══════════════════════════════════════════════╝");
    }

    private void emitirCredencialInterativo() {
        io.secao("Emitir credencial");
        try {
            String doc = io.texto("Documento de identidade: ");
            String aptidao = io.texto("Aptidão médica (resumo): ");
            String contato = io.texto("Contato de emergência: ");
            boolean prof = io.simNao("Você é profissional certificado?");
            List<Categoria> todas = categoriaDAO.listar();
            io.print("Categorias autorizadas (informe os números separados por vírgula):");
            for (Categoria cat : todas) {
                io.print("  " + cat.getId() + ") " + cat.getNome()
                        + (cat.isExigeProfissional() ? " (exige profissional)" : ""));
            }
            String escolha = io.texto("Ex.: 1,2,3 -> ");
            List<Categoria> selec = todas.stream()
                    .filter(cat -> contemId(escolha, cat.getId()))
                    .toList();
            String codigo = "ORB-" + atual.getId() + "-" + LocalDate.now().getYear();
            credencialService.emitir(atual.getId(), codigo, prof, LocalDate.now().plusYears(2),
                    doc, aptidao, contato, selec);
            io.sucesso("Credencial emitida e ATIVA. Dados sensíveis cifrados (AES-GCM).");
        } catch (RegraNegocioException e) {
            io.erro(e.getMessage());
        } catch (RuntimeException e) {
            io.erro("Falha ao emitir: " + e.getMessage());
        }
    }

    private void sobreACarteira() {
        io.titulo("Sobre a carteira");
        io.info("Transparência sobre cada dado e como ele é protegido (alinhado à LGPD).");
        io.secao("Código");
        io.info("O que é: identificador que autoriza suas viagens. Não é sensível.");
        io.secao("Categorias e validade");
        io.info("O que é: categorias que você pode viajar e até quando. Usadas na reserva.");
        io.secao("Documento de identidade");
        io.info("Por que: exigência legal de embarque. Como protegemos: cifrado (AES-GCM), exibido mascarado.");
        io.secao("Aptidão médica");
        io.info("Por que: segurança do voo. Como protegemos: cifrado; a chave fica fora do banco.");
        io.secao("Contato de emergência");
        io.info("Por que: acionar alguém em imprevistos. Como protegemos: cifrado e mascarado.");
        io.vazio();
        io.info("Nunca guardamos esses dados em texto puro, e a interface sempre os mascara.");
        io.pausar();
    }

    // ============================ Companheiro de bordo ============================

    private void telaCompanheiro() {
        io.titulo("Companheiro de bordo");
        List<Reserva> reservas = reservaService.minhasViagens(atual.getId());
        Optional<Reserva> proxima = reservas.stream()
                .filter(r -> r.getViagem() != null && !r.getViagem().getDataPartida().isBefore(LocalDate.now()))
                .min((a, b) -> a.getViagem().getDataPartida().compareTo(b.getViagem().getDataPartida()));

        if (proxima.isPresent()) {
            Viagem v = proxima.get().getViagem();
            long dias = companheiro.diasAteEmbarque(v.getDataPartida());
            io.secao("Contagem regressiva");
            io.info("Próximo embarque: " + descricaoViagem(v));
            io.info(dias > 0 ? ("Faltam " + dias + " dia(s) para o embarque.") : "É hoje!");
            io.secao("Mensagem do dia");
            io.info(companheiro.mensagemDoDia(atual.getPerfil(), dias));
        } else {
            io.secao("Mensagem do dia");
            io.info(companheiro.mensagemDoDia(atual.getPerfil(), -1));
            io.info("(Reserve uma viagem para ativar a contagem regressiva.)");
        }

        io.secao("Checklist de embarque");
        companheiro.checklistEmbarque(atual.getPerfil()).forEach(item -> io.info("☐ " + item));

        if (atual.getPerfil() == Perfil.TRABALHO) {
            io.secao("Canais de apoio");
            companheiro.canaisDeApoio().forEach(io::info);
            io.vazio();
            io.aviso(companheiro.notaResponsabilidade());
        }
        io.pausar();
    }

    // ============================ Perfil ============================

    private void telaPerfil() {
        io.titulo("Perfil");
        io.info("👤 " + atual.getNome() + (atual.isVerificado() ? "  ✔ verificado" : ""));
        io.info("Perfil: " + atual.getPerfil().getRotulo() + " · " + atual.getEmail());
        io.vazio();
        io.print(" 1) Viagens   2) Credencial   3) Amigos   4) Privacidade   5) Trocar perfil   0) Voltar");
        int op = io.inteiro("Opção: ", 0, 5);
        switch (op) {
            case 1 -> minhasViagens();
            case 2 -> telaCredencial();
            case 3 -> abaAmigos();
            case 4 -> abaPrivacidade();
            case 5 -> trocarPerfil();
            default -> { }
        }
    }

    private void abaAmigos() {
        io.secao("Amigos");
        List<Usuario> amigos = amizadeDAO.listarAmigos(atual.getId());
        if (amigos.isEmpty()) {
            io.info("Você ainda não tem amigos na rede.");
        } else {
            amigos.forEach(u -> io.info("• " + u.getNome() + (u.isVerificado() ? " ✔" : "")
                    + " · " + u.getPerfil().getRotulo()));
        }
        io.pausar();
    }

    private void abaPrivacidade() {
        io.secao("Privacidade");
        io.info("Compartilhar minhas viagens no feed (opt-in): "
                + (compartilharViagens ? "ATIVADO" : "desativado"));
        if (io.simNao("Alternar?")) {
            compartilharViagens = !compartilharViagens;
            io.sucesso("Agora: " + (compartilharViagens ? "compartilhando" : "privado")
                    + ". (Preferência de sessão nesta versão.)");
        }
        io.pausar();
    }

    private void trocarPerfil() {
        Perfil novo = atual.getPerfil() == Perfil.LAZER ? Perfil.TRABALHO : Perfil.LAZER;
        if (io.simNao("Mudar para " + novo.getRotulo() + "?")) {
            autenticacao.atualizarPerfil(atual, novo);
            io.sucesso("Perfil atualizado para " + novo.getRotulo() + ".");
        }
        io.pausar();
    }

    // ============================ Helpers ============================

    private String nomeAutor(Integer idAutor) {
        if (idAutor == null) {
            return "Órbita (sistema)";
        }
        return usuarioDAO.buscarPorId(idAutor)
                .map(u -> u.getNome() + (u.isVerificado() ? " ✔" : ""))
                .orElse("usuário #" + idAutor);
    }

    private String descricaoViagem(Viagem v) {
        return v.getCorpo().getNome() + " · " + v.getCategoria().getNome()
                + " · " + DATA.format(v.getDataPartida());
    }

    private static String valor(String s) {
        return (s == null || s.isBlank()) ? "—" : s;
    }

    private static boolean contemId(String csv, int id) {
        for (String parte : csv.split(",")) {
            if (parte.trim().equals(String.valueOf(id))) {
                return true;
            }
        }
        return false;
    }

    private static String pad(String s, int largura) {
        if (s.length() >= largura) {
            return s.substring(0, largura);
        }
        return s + " ".repeat(largura - s.length());
    }

    private static int maiorIdPost(List<Post> posts) {
        return posts.stream().mapToInt(Post::getId).max().orElse(0);
    }

    private static int maiorIdViagem(List<Viagem> viagens) {
        return viagens.stream().mapToInt(Viagem::getId).max().orElse(0);
    }
}
