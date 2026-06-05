package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Acesso à tabela CURTIDA. */
public class CurtidaDAO {

    public boolean curtiu(int idPost, int idUsuario) {
        String sql = "SELECT 1 FROM CURTIDA WHERE id_post = ? AND id_usuario = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao verificar curtida.", e);
        }
    }

    /** Curte (idempotente: ignora se já existe). */
    public void curtir(int idPost, int idUsuario) {
        if (curtiu(idPost, idUsuario)) {
            return;
        }
        String sql = "INSERT INTO CURTIDA (id_post, id_usuario) VALUES (?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao curtir.", e);
        }
    }

    public void descurtir(int idPost, int idUsuario) {
        String sql = "DELETE FROM CURTIDA WHERE id_post = ? AND id_usuario = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao descurtir.", e);
        }
    }

    public int contar(int idPost) {
        String sql = "SELECT COUNT(*) FROM CURTIDA WHERE id_post = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPost);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao contar curtidas.", e);
        }
    }
}
