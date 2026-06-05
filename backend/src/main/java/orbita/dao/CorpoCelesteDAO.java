package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import orbita.modelo.CorpoCeleste;
import orbita.modelo.EstacaoOrbital;
import orbita.modelo.Planeta;
import orbita.modelo.Satelite;
import orbita.modelo.TipoCorpo;

/**
 * Acesso à tabela CORPO_CELESTE. Instancia o subtipo correto conforme o
 * discriminador {@code tipo} (polimorfismo na leitura).
 */
public class CorpoCelesteDAO {

    public List<CorpoCeleste> listar() {
        String sql = "SELECT * FROM CORPO_CELESTE ORDER BY nome";
        List<CorpoCeleste> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar corpos celestes.", e);
        }
    }

    public Optional<CorpoCeleste> buscarPorId(int id) {
        String sql = "SELECT * FROM CORPO_CELESTE WHERE id_corpo = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar corpo celeste.", e);
        }
    }

    /** Cria a instância concreta conforme CORPO_CELESTE.tipo. */
    static CorpoCeleste mapear(ResultSet rs) throws SQLException {
        TipoCorpo tipo = TipoCorpo.de(rs.getString("tipo"));
        int id = rs.getInt("id_corpo");
        String nome = rs.getString("nome");
        double gravidade = rs.getDouble("gravidade");
        long distancia = rs.getLong("distancia_km");
        double temp = rs.getDouble("temp_media_c");
        double diaH = rs.getDouble("duracao_dia_h");
        String desc = rs.getString("descricao");

        CorpoCeleste corpo = switch (tipo) {
            case PLANETA -> new Planeta(id, nome, gravidade, distancia, temp, diaH, desc);
            case SATELITE -> new Satelite(id, nome, gravidade, distancia, temp, diaH, desc);
            case ESTACAO -> new EstacaoOrbital(id, nome, gravidade, distancia, temp, diaH, desc);
        };
        return corpo;
    }
}
