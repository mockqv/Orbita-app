package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import orbita.modelo.Companhia;

/** Acesso à tabela COMPANHIA. */
public class CompanhiaDAO {

    public List<Companhia> listar() {
        String sql = "SELECT * FROM COMPANHIA ORDER BY nome";
        List<Companhia> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar companhias.", e);
        }
    }

    public Optional<Companhia> buscarPorId(int id) {
        String sql = "SELECT * FROM COMPANHIA WHERE id_companhia = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar companhia.", e);
        }
    }

    static Companhia mapear(ResultSet rs) throws SQLException {
        Companhia c = new Companhia();
        c.setId(rs.getInt("id_companhia"));
        c.setNome(rs.getString("nome"));
        c.setFrota(rs.getString("frota"));
        int ano = rs.getInt("ano_fundacao");
        c.setAnoFundacao(rs.wasNull() ? null : ano);
        c.setVerificada("S".equalsIgnoreCase(rs.getString("verificada")));
        return c;
    }
}
