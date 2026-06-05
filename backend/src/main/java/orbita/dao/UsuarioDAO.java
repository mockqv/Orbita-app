package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import orbita.modelo.Perfil;
import orbita.modelo.Usuario;

/** Acesso à tabela USUARIO. */
public class UsuarioDAO {

    /** Insere e devolve o id gerado. */
    public int inserir(Usuario u) {
        String sql = "INSERT INTO USUARIO (nome, email, senha_hash, perfil, verificado) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID_USUARIO"})) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setString(5, u.isVerificado() ? "S" : "N");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    u.setId(id);
                    return id;
                }
            }
            throw new DaoException("Falha ao obter id do usuário inserido.");
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir usuário.", e);
        }
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        String sql = "SELECT * FROM USUARIO WHERE email = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar usuário por e-mail.", e);
        }
    }

    public Optional<Usuario> buscarPorId(int id) {
        String sql = "SELECT * FROM USUARIO WHERE id_usuario = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar usuário por id.", e);
        }
    }

    public boolean existeEmail(String email) {
        String sql = "SELECT 1 FROM USUARIO WHERE email = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao verificar e-mail.", e);
        }
    }

    public List<Usuario> listar() {
        String sql = "SELECT * FROM USUARIO ORDER BY nome";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar usuários.", e);
        }
    }

    /** Atualiza dados editáveis (nome, perfil, selo de verificação). */
    public void atualizar(Usuario u) {
        String sql = "UPDATE USUARIO SET nome = ?, perfil = ?, verificado = ? WHERE id_usuario = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getPerfil().name());
            ps.setString(3, u.isVerificado() ? "S" : "N");
            ps.setInt(4, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar usuário.", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(Perfil.de(rs.getString("perfil")));
        u.setVerificado("S".equalsIgnoreCase(rs.getString("verificado")));
        java.sql.Date d = rs.getDate("data_cadastro");
        if (d != null) {
            u.setDataCadastro(d.toLocalDate());
        }
        return u;
    }
}
