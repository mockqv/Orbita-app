package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import orbita.modelo.PlanoParticipante;

/** Acesso à tabela PLANO_PARTICIPANTE. */
public class PlanoParticipanteDAO {

    public boolean participa(int idPost, int idUsuario) {
        String sql = "SELECT 1 FROM PLANO_PARTICIPANTE WHERE id_post = ? AND id_usuario = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao verificar participação no plano.", e);
        }
    }

    /** Entra no plano (idempotente). */
    public void entrar(int idPost, int idUsuario, String papel) {
        if (participa(idPost, idUsuario)) {
            return;
        }
        String sql = "INSERT INTO PLANO_PARTICIPANTE (id_post, id_usuario, papel) VALUES (?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            ps.setInt(2, idUsuario);
            ps.setString(3, papel);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao entrar no plano.", e);
        }
    }

    /** Sai do plano (idempotente). */
    public void sair(int idPost, int idUsuario) {
        String sql = "DELETE FROM PLANO_PARTICIPANTE WHERE id_post = ? AND id_usuario = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao sair do plano.", e);
        }
    }

    public List<PlanoParticipante> listarPorPlano(int idPost) {
        String sql = "SELECT pp.*, u.nome AS usuario_nome FROM PLANO_PARTICIPANTE pp "
                + "JOIN USUARIO u ON u.id_usuario = pp.id_usuario "
                + "WHERE pp.id_post = ? ORDER BY pp.papel, u.nome";
        List<PlanoParticipante> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PlanoParticipante pp = new PlanoParticipante();
                    pp.setIdPost(rs.getInt("id_post"));
                    pp.setIdUsuario(rs.getInt("id_usuario"));
                    pp.setPapel(rs.getString("papel"));
                    pp.setUsuarioNome(rs.getString("usuario_nome"));
                    lista.add(pp);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar participantes do plano.", e);
        }
    }

    public int contar(int idPost) {
        String sql = "SELECT COUNT(*) FROM PLANO_PARTICIPANTE WHERE id_post = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao contar participantes.", e);
        }
    }
}
