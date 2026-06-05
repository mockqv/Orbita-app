package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import orbita.modelo.Categoria;

/** Acesso à tabela CATEGORIA. */
public class CategoriaDAO {

    public List<Categoria> listar() {
        String sql = "SELECT * FROM CATEGORIA ORDER BY id_categoria";
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar categorias.", e);
        }
    }

    public Optional<Categoria> buscarPorId(int id) {
        String sql = "SELECT * FROM CATEGORIA WHERE id_categoria = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar categoria.", e);
        }
    }

    static Categoria mapear(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setId(rs.getInt("id_categoria"));
        c.setNome(rs.getString("nome"));
        c.setDescricao(rs.getString("descricao"));
        c.setExigeProfissional("S".equalsIgnoreCase(rs.getString("exige_profissional")));
        return c;
    }
}
