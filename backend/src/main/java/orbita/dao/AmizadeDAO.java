package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import orbita.modelo.Amizade;
import orbita.modelo.Perfil;
import orbita.modelo.Usuario;

/** Acesso à tabela AMIZADE (grafo social). */
public class AmizadeDAO {

    /** Cria/garante uma solicitação de amizade pendente. */
    public void solicitar(int idUsuario, int idAmigo) {
        if (existe(idUsuario, idAmigo)) {
            return;
        }
        String sql = "INSERT INTO AMIZADE (id_usuario, id_amigo, status) VALUES (?, ?, 'PENDENTE')";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idAmigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao solicitar amizade.", e);
        }
    }

    public void aceitar(int idUsuario, int idAmigo) {
        String sql = "UPDATE AMIZADE SET status = 'ACEITO' WHERE id_usuario = ? AND id_amigo = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idAmigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao aceitar amizade.", e);
        }
    }

    private boolean existe(int idUsuario, int idAmigo) {
        String sql = "SELECT 1 FROM AMIZADE WHERE id_usuario = ? AND id_amigo = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idAmigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao verificar amizade.", e);
        }
    }

    /** Amigos aceitos (em qualquer direção da aresta). */
    public List<Usuario> listarAmigos(int idUsuario) {
        String sql = """
                SELECT u.* FROM USUARIO u
                WHERE u.id_usuario IN (
                    SELECT id_amigo   FROM AMIZADE WHERE id_usuario = ? AND status = 'ACEITO'
                    UNION
                    SELECT id_usuario FROM AMIZADE WHERE id_amigo   = ? AND status = 'ACEITO'
                )
                ORDER BY u.nome
                """;
        List<Usuario> amigos = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id_usuario"));
                    u.setNome(rs.getString("nome"));
                    u.setEmail(rs.getString("email"));
                    u.setPerfil(Perfil.de(rs.getString("perfil")));
                    u.setVerificado("S".equalsIgnoreCase(rs.getString("verificado")));
                    amigos.add(u);
                }
            }
            return amigos;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar amigos.", e);
        }
    }

    /** Amigos que possuem reserva confirmada (trilho "Amigos viajando"). */
    public List<Usuario> listarAmigosViajando(int idUsuario) {
        List<Usuario> viajando = new ArrayList<>();
        String sql = """
                SELECT DISTINCT u.id_usuario, u.nome, u.email, u.perfil, u.verificado
                FROM USUARIO u
                JOIN RESERVA r ON r.id_usuario = u.id_usuario AND r.status = 'CONFIRMADA'
                WHERE u.id_usuario IN (
                    SELECT id_amigo   FROM AMIZADE WHERE id_usuario = ? AND status = 'ACEITO'
                    UNION
                    SELECT id_usuario FROM AMIZADE WHERE id_amigo   = ? AND status = 'ACEITO'
                )
                ORDER BY u.nome
                """;
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id_usuario"));
                    u.setNome(rs.getString("nome"));
                    u.setEmail(rs.getString("email"));
                    u.setPerfil(Perfil.de(rs.getString("perfil")));
                    u.setVerificado("S".equalsIgnoreCase(rs.getString("verificado")));
                    viajando.add(u);
                }
            }
            return viajando;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar amigos viajando.", e);
        }
    }

    public int inserir(Amizade a) {
        String sql = "INSERT INTO AMIZADE (id_usuario, id_amigo, status) VALUES (?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getIdUsuario());
            ps.setInt(2, a.getIdAmigo());
            ps.setString(3, a.getStatus());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir amizade.", e);
        }
    }
}
