package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import orbita.modelo.Categoria;
import orbita.modelo.Credencial;
import orbita.modelo.StatusCredencial;

/**
 * Acesso à tabela CREDENCIAL e à M:N CREDENCIAL_CATEGORIA.
 *
 * <p>Os campos sensíveis recebidos/devolvidos aqui já estão <b>cifrados</b>;
 * a cifragem/decifragem é responsabilidade do serviço (regra imutável 1).
 */
public class CredencialDAO {

    /** Insere a credencial e suas categorias autorizadas (transação única). */
    public int inserir(Credencial c) {
        String sql = "INSERT INTO CREDENCIAL "
                + "(id_usuario, codigo, profissional, validade, status, "
                + " doc_identidade_cif, aptidao_medica_cif, contato_emergencia_cif) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID_CREDENCIAL"})) {
                    ps.setInt(1, c.getIdUsuario());
                    ps.setString(2, c.getCodigo());
                    ps.setString(3, c.isProfissional() ? "S" : "N");
                    ps.setDate(4, java.sql.Date.valueOf(c.getValidade()));
                    ps.setString(5, c.getStatus().name());
                    ps.setString(6, c.getDocIdentidadeCif());
                    ps.setString(7, c.getAptidaoMedicaCif());
                    ps.setString(8, c.getContatoEmergenciaCif());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new DaoException("Falha ao obter id da credencial.");
                        }
                        id = rs.getInt(1);
                    }
                }
                c.setId(id);
                for (Categoria cat : c.getCategoriasAutorizadas()) {
                    inserirCategoria(con, id, cat.getId());
                }
                con.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e instanceof DaoException de ? de
                        : new DaoException("Erro ao inserir credencial.", e);
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir credencial.", e);
        }
    }

    private void inserirCategoria(Connection con, int idCredencial, int idCategoria) throws SQLException {
        String sql = "INSERT INTO CREDENCIAL_CATEGORIA (id_credencial, id_categoria) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCredencial);
            ps.setInt(2, idCategoria);
            ps.executeUpdate();
        }
    }

    public void adicionarCategoria(int idCredencial, int idCategoria) {
        try (Connection con = ConnectionFactory.getConnection()) {
            inserirCategoria(con, idCredencial, idCategoria);
        } catch (SQLException e) {
            throw new DaoException("Erro ao autorizar categoria na credencial.", e);
        }
    }

    public void atualizarStatus(int idCredencial, StatusCredencial status) {
        String sql = "UPDATE CREDENCIAL SET status = ? WHERE id_credencial = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, idCredencial);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar status da credencial.", e);
        }
    }

    public Optional<Credencial> buscarPorUsuario(int idUsuario) {
        String sql = "SELECT * FROM CREDENCIAL WHERE id_usuario = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Credencial c = mapear(rs);
                carregarCategorias(con, c);
                return Optional.of(c);
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar credencial.", e);
        }
    }

    private void carregarCategorias(Connection con, Credencial c) throws SQLException {
        String sql = "SELECT ca.* FROM CATEGORIA ca "
                + "JOIN CREDENCIAL_CATEGORIA cc ON cc.id_categoria = ca.id_categoria "
                + "WHERE cc.id_credencial = ? ORDER BY ca.id_categoria";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    c.getCategoriasAutorizadas().add(CategoriaDAO.mapear(rs));
                }
            }
        }
    }

    private Credencial mapear(ResultSet rs) throws SQLException {
        Credencial c = new Credencial();
        c.setId(rs.getInt("id_credencial"));
        c.setIdUsuario(rs.getInt("id_usuario"));
        c.setCodigo(rs.getString("codigo"));
        c.setProfissional("S".equalsIgnoreCase(rs.getString("profissional")));
        c.setValidade(rs.getDate("validade").toLocalDate());
        c.setStatus(StatusCredencial.de(rs.getString("status")));
        c.setDocIdentidadeCif(rs.getString("doc_identidade_cif"));
        c.setAptidaoMedicaCif(rs.getString("aptidao_medica_cif"));
        c.setContatoEmergenciaCif(rs.getString("contato_emergencia_cif"));
        return c;
    }
}
