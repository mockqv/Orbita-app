package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import orbita.modelo.Post;
import orbita.modelo.PostMissao;
import orbita.modelo.PostNoticia;
import orbita.modelo.PostPlano;
import orbita.modelo.TipoPost;

/**
 * Acesso ao feed (POST + subtipos). A leitura é polimórfica: monta
 * {@link PostNoticia}, {@link PostMissao} ou {@link PostPlano} conforme
 * o discriminador {@code tipo}, já com contadores de curtidas/comentários.
 */
public class PostDAO {

    private static final String SELECT_FEED = """
            SELECT p.id_post, p.tipo, p.titulo, p.texto, p.data_pub, p.id_autor, p.id_corpo, p.imagem_url,
                   n.fonte, n.url, n.categoria_noticia,
                   m.id_companhia AS m_companhia, m.id_viagem AS m_viagem, m.vagas AS m_vagas, m.verificada AS m_verificada,
                   pl.id_viagem AS pl_viagem, pl.status AS pl_status,
                   (SELECT COUNT(*) FROM CURTIDA c            WHERE c.id_post  = p.id_post) AS qt_curtidas,
                   (SELECT COUNT(*) FROM COMENTARIO co        WHERE co.id_post = p.id_post) AS qt_comentarios,
                   (SELECT COUNT(*) FROM PLANO_PARTICIPANTE pp WHERE pp.id_post = p.id_post) AS qt_part,
                   (SELECT LISTAGG(u.nome, ' · ') WITHIN GROUP (ORDER BY pp.papel, u.nome)
                      FROM PLANO_PARTICIPANTE pp JOIN USUARIO u ON u.id_usuario = pp.id_usuario
                     WHERE pp.id_post = p.id_post) AS pl_participantes
            FROM POST p
            LEFT JOIN POST_NOTICIA n ON n.id_post = p.id_post
            LEFT JOIN POST_MISSAO  m ON m.id_post = p.id_post
            LEFT JOIN POST_PLANO  pl ON pl.id_post = p.id_post
            """;

    public List<Post> listarFeed() {
        List<Post> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_FEED + " ORDER BY p.data_pub DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao carregar o feed.", e);
        }
    }

    public Optional<Post> buscarPorId(int id) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_FEED + " WHERE p.id_post = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar post.", e);
        }
    }

    /** Cria um plano de amigos (POST + POST_PLANO) numa transação. */
    public int inserirPlano(PostPlano p, Integer idAutor) {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id = inserirBase(con, p, idAutor);
                String sql = "INSERT INTO POST_PLANO (id_post, id_viagem, status) VALUES (?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    setIntOrNull(ps, 2, p.getIdViagem());
                    ps.setString(3, p.getStatus());
                    ps.executeUpdate();
                }
                con.commit();
                return id;
            } catch (SQLException e) {
                con.rollback();
                throw new DaoException("Erro ao criar plano.", e);
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao criar plano.", e);
        }
    }

    /** Cria uma notícia do sistema (POST + POST_NOTICIA). */
    public int inserirNoticia(PostNoticia p, Integer idAutor) {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id = inserirBase(con, p, idAutor);
                String sql = "INSERT INTO POST_NOTICIA (id_post, fonte, url, categoria_noticia) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.setString(2, p.getFonte());
                    ps.setString(3, p.getUrl());
                    ps.setString(4, p.getCategoriaNoticia());
                    ps.executeUpdate();
                }
                con.commit();
                return id;
            } catch (SQLException e) {
                con.rollback();
                throw new DaoException("Erro ao criar notícia.", e);
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao criar notícia.", e);
        }
    }

    private int inserirBase(Connection con, Post p, Integer idAutor) throws SQLException {
        String sql = "INSERT INTO POST (tipo, titulo, texto, id_autor, id_corpo, imagem_url) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID_POST"})) {
            ps.setString(1, p.getTipo().name());
            ps.setString(2, p.getTitulo());
            ps.setString(3, p.getTexto());
            setIntOrNull(ps, 4, idAutor);
            setIntOrNull(ps, 5, p.getIdCorpo());
            ps.setString(6, p.getImagemUrl());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                    return p.getId();
                }
            }
            throw new DaoException("Falha ao obter id do post.");
        }
    }

    private static void setIntOrNull(PreparedStatement ps, int idx, Integer valor) throws SQLException {
        if (valor == null) {
            ps.setNull(idx, java.sql.Types.NUMERIC);
        } else {
            ps.setInt(idx, valor);
        }
    }

    private Post mapear(ResultSet rs) throws SQLException {
        TipoPost tipo = TipoPost.de(rs.getString("tipo"));
        Post p = switch (tipo) {
            case NOTICIA -> {
                PostNoticia n = new PostNoticia();
                n.setFonte(rs.getString("fonte"));
                n.setUrl(rs.getString("url"));
                n.setCategoriaNoticia(rs.getString("categoria_noticia"));
                yield n;
            }
            case MISSAO -> {
                PostMissao m = new PostMissao();
                m.setIdCompanhia(intOuNull(rs, "m_companhia"));
                m.setIdViagem(intOuNull(rs, "m_viagem"));
                m.setVagas(rs.getInt("m_vagas"));
                m.setVerificada("S".equalsIgnoreCase(rs.getString("m_verificada")));
                yield m;
            }
            case PLANO -> {
                PostPlano pl = new PostPlano();
                pl.setIdViagem(intOuNull(rs, "pl_viagem"));
                pl.setStatus(rs.getString("pl_status"));
                pl.setParticipantes(rs.getInt("qt_part"));
                pl.setParticipantesNomes(rs.getString("pl_participantes"));
                yield pl;
            }
        };
        p.setId(rs.getInt("id_post"));
        p.setTitulo(rs.getString("titulo"));
        p.setTexto(rs.getString("texto"));
        java.sql.Timestamp ts = rs.getTimestamp("data_pub");
        if (ts != null) {
            p.setDataPub(ts.toLocalDateTime());
        }
        p.setIdAutor(intOuNull(rs, "id_autor"));
        p.setIdCorpo(intOuNull(rs, "id_corpo"));
        p.setImagemUrl(rs.getString("imagem_url"));
        p.setCurtidas(rs.getInt("qt_curtidas"));
        p.setComentarios(rs.getInt("qt_comentarios"));
        return p;
    }

    private static Integer intOuNull(ResultSet rs, String coluna) throws SQLException {
        int v = rs.getInt(coluna);
        return rs.wasNull() ? null : v;
    }
}
