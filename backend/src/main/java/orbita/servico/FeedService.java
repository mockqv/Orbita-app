package orbita.servico;

import java.util.List;

import orbita.dao.ComentarioDAO;
import orbita.dao.CurtidaDAO;
import orbita.dao.PlanoParticipanteDAO;
import orbita.dao.PostDAO;
import orbita.modelo.Comentario;
import orbita.modelo.PlanoParticipante;
import orbita.modelo.Post;
import orbita.modelo.PostPlano;

/** Operações do feed: leitura polimórfica, curtidas, comentários e planos. */
public class FeedService {

    private final PostDAO postDAO;
    private final CurtidaDAO curtidaDAO;
    private final ComentarioDAO comentarioDAO;
    private final PlanoParticipanteDAO participanteDAO;

    public FeedService() {
        this(new PostDAO(), new CurtidaDAO(), new ComentarioDAO(), new PlanoParticipanteDAO());
    }

    public FeedService(PostDAO postDAO, CurtidaDAO curtidaDAO,
                       ComentarioDAO comentarioDAO, PlanoParticipanteDAO participanteDAO) {
        this.postDAO = postDAO;
        this.curtidaDAO = curtidaDAO;
        this.comentarioDAO = comentarioDAO;
        this.participanteDAO = participanteDAO;
    }

    public List<Post> feed() {
        return postDAO.listarFeed();
    }

    public Post detalhe(int idPost) {
        return postDAO.buscarPorId(idPost)
                .orElseThrow(() -> new RegraNegocioException("Post não encontrado."));
    }

    public boolean curtiu(int idPost, int idUsuario) {
        return curtidaDAO.curtiu(idPost, idUsuario);
    }

    /** Alterna a curtida do usuário e devolve o estado final (curtiu?). */
    public boolean alternarCurtida(int idPost, int idUsuario) {
        if (curtidaDAO.curtiu(idPost, idUsuario)) {
            curtidaDAO.descurtir(idPost, idUsuario);
            return false;
        }
        curtidaDAO.curtir(idPost, idUsuario);
        return true;
    }

    public Comentario comentar(int idPost, int idUsuario, String texto) {
        if (texto == null || texto.isBlank()) {
            throw new RegraNegocioException("O comentário não pode ser vazio.");
        }
        Comentario c = new Comentario(idPost, idUsuario, texto.trim());
        comentarioDAO.inserir(c);
        return c;
    }

    public List<Comentario> comentarios(int idPost) {
        return comentarioDAO.listarPorPost(idPost);
    }

    /** Entra em um plano de amigos (ação "Entrar"). Valida tipo e situação. */
    public void entrarNoPlano(Post post, int idUsuario) {
        if (!(post instanceof PostPlano plano)) {
            throw new RegraNegocioException("Este post não é um plano de amigos.");
        }
        if (!plano.estaAberto()) {
            throw new RegraNegocioException("Este plano está fechado.");
        }
        participanteDAO.entrar(plano.getId(), idUsuario, PlanoParticipante.PARTICIPANTE);
    }

    public List<PlanoParticipante> participantes(int idPost) {
        return participanteDAO.listarPorPlano(idPost);
    }

    public boolean participa(int idPost, int idUsuario) {
        return participanteDAO.participa(idPost, idUsuario);
    }

    /** Sai de um plano de amigos. */
    public void sairDoPlano(Post post, int idUsuario) {
        if (!(post instanceof PostPlano)) {
            throw new RegraNegocioException("Este post não é um plano de amigos.");
        }
        participanteDAO.sair(post.getId(), idUsuario);
    }
}
