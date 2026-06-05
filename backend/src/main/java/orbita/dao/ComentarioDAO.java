package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import orbita.modelo.Comentario;

/** Acesso à tabela COMENTARIO. */
public class ComentarioDAO {

    public int inserir(Comentario c) {
        String sql = "INSERT INTO COMENTARIO (id_post, id_usuario, texto) VALUES (?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID_COMENTARIO"})) {
            ps.setInt(1, c.getIdPost());
            ps.setInt(2, c.getIdUsuario());
            ps.setString(3, c.getTexto());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setId(rs.getInt(1));
                    return c.getId();
                }
            }
            throw new DaoException("Falha ao obter id do comentário.");
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir comentário.", e);
        }
    }

    public List<Comentario> listarPorPost(int idPost) {
        String sql = "SELECT c.*, u.nome AS autor FROM COMENTARIO c "
                + "JOIN USUARIO u ON u.id_usuario = c.id_usuario "
                + "WHERE c.id_post = ? ORDER BY c.data";
        List<Comentario> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comentario c = new Comentario();
                    c.setId(rs.getInt("id_comentario"));
                    c.setIdPost(rs.getInt("id_post"));
                    c.setIdUsuario(rs.getInt("id_usuario"));
                    c.setTexto(rs.getString("texto"));
                    java.sql.Timestamp ts = rs.getTimestamp("data");
                    if (ts != null) {
                        c.setData(ts.toLocalDateTime());
                    }
                    c.setAutorNome(rs.getString("autor"));
                    lista.add(c);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar comentários.", e);
        }
    }
}
