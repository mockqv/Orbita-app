package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import orbita.modelo.Categoria;
import orbita.modelo.Companhia;
import orbita.modelo.CorpoCeleste;
import orbita.modelo.EstacaoOrbital;
import orbita.modelo.Perfil;
import orbita.modelo.Planeta;
import orbita.modelo.Satelite;
import orbita.modelo.StatusViagem;
import orbita.modelo.TipoCorpo;
import orbita.modelo.Viagem;

/**
 * Acesso à tabela VIAGEM. As consultas trazem, por join, o corpo celeste,
 * a companhia e a categoria já preenchidos para exibição na ficha.
 */
public class ViagemDAO {

    private static final String SELECT_BASE = """
            SELECT v.id_viagem, v.id_corpo, v.id_companhia, v.id_categoria, v.tipo,
                   v.data_partida, v.duracao_dias, v.preco, v.vagas_total,
                   v.vagas_disponiveis, v.status, v.imagem_url,
                   cc.nome AS corpo_nome, cc.tipo AS corpo_tipo, cc.gravidade,
                   cc.distancia_km, cc.temp_media_c, cc.duracao_dia_h, cc.descricao AS corpo_desc,
                   co.nome AS comp_nome, co.frota, co.ano_fundacao, co.verificada,
                   ca.nome AS cat_nome, ca.descricao AS cat_desc, ca.exige_profissional
            FROM VIAGEM v
            JOIN CORPO_CELESTE cc ON cc.id_corpo = v.id_corpo
            JOIN COMPANHIA co    ON co.id_companhia = v.id_companhia
            JOIN CATEGORIA ca    ON ca.id_categoria = v.id_categoria
            """;

    public List<Viagem> listar() {
        return consultar(SELECT_BASE + " ORDER BY v.data_partida", null);
    }

    public List<Viagem> listarPorCategoria(int idCategoria) {
        return consultar(SELECT_BASE + " WHERE v.id_categoria = ? ORDER BY v.data_partida", idCategoria);
    }

    public Optional<Viagem> buscarPorId(int id) {
        List<Viagem> r = consultar(SELECT_BASE + " WHERE v.id_viagem = ?", id);
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    private List<Viagem> consultar(String sql, Integer parametro) {
        List<Viagem> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao consultar viagens.", e);
        }
    }

    /**
     * Baixa uma vaga da viagem (participa de transação externa). Encerra a
     * viagem quando a última vaga é consumida. Lança {@link DaoException} se
     * não houver vaga disponível.
     */
    public void decrementarVaga(Connection con, int idViagem) throws SQLException {
        String sql = """
                UPDATE VIAGEM
                   SET vagas_disponiveis = vagas_disponiveis - 1,
                       status = CASE WHEN vagas_disponiveis - 1 <= 0 THEN 'ENCERRADA' ELSE status END
                 WHERE id_viagem = ? AND vagas_disponiveis > 0 AND status = 'ABERTA'
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idViagem);
            if (ps.executeUpdate() == 0) {
                throw new DaoException("Sem vagas disponíveis para a viagem " + idViagem + ".");
            }
        }
    }

    private Viagem mapear(ResultSet rs) throws SQLException {
        Viagem v = new Viagem();
        v.setId(rs.getInt("id_viagem"));
        v.setIdCorpo(rs.getInt("id_corpo"));
        v.setIdCompanhia(rs.getInt("id_companhia"));
        v.setIdCategoria(rs.getInt("id_categoria"));
        v.setTipo(Perfil.de(rs.getString("tipo")));
        v.setDataPartida(rs.getDate("data_partida").toLocalDate());
        v.setDuracaoDias(rs.getInt("duracao_dias"));
        v.setPreco(rs.getBigDecimal("preco"));
        v.setVagasTotal(rs.getInt("vagas_total"));
        v.setVagasDisponiveis(rs.getInt("vagas_disponiveis"));
        v.setStatus(StatusViagem.de(rs.getString("status")));
        v.setImagemUrl(rs.getString("imagem_url"));
        v.setCorpo(mapearCorpo(rs));
        v.setCompanhia(mapearCompanhia(rs));
        v.setCategoria(mapearCategoria(rs));
        return v;
    }

    private CorpoCeleste mapearCorpo(ResultSet rs) throws SQLException {
        TipoCorpo tipo = TipoCorpo.de(rs.getString("corpo_tipo"));
        int id = rs.getInt("id_corpo");
        String nome = rs.getString("corpo_nome");
        double g = rs.getDouble("gravidade");
        long dist = rs.getLong("distancia_km");
        double temp = rs.getDouble("temp_media_c");
        double dia = rs.getDouble("duracao_dia_h");
        String desc = rs.getString("corpo_desc");
        return switch (tipo) {
            case PLANETA -> new Planeta(id, nome, g, dist, temp, dia, desc);
            case SATELITE -> new Satelite(id, nome, g, dist, temp, dia, desc);
            case ESTACAO -> new EstacaoOrbital(id, nome, g, dist, temp, dia, desc);
        };
    }

    private Companhia mapearCompanhia(ResultSet rs) throws SQLException {
        Companhia c = new Companhia();
        c.setId(rs.getInt("id_companhia"));
        c.setNome(rs.getString("comp_nome"));
        c.setFrota(rs.getString("frota"));
        int ano = rs.getInt("ano_fundacao");
        c.setAnoFundacao(rs.wasNull() ? null : ano);
        c.setVerificada("S".equalsIgnoreCase(rs.getString("verificada")));
        return c;
    }

    private Categoria mapearCategoria(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setId(rs.getInt("id_categoria"));
        c.setNome(rs.getString("cat_nome"));
        c.setDescricao(rs.getString("cat_desc"));
        c.setExigeProfissional("S".equalsIgnoreCase(rs.getString("exige_profissional")));
        return c;
    }
}
