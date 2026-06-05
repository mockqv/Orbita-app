package orbita.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import orbita.modelo.Reserva;
import orbita.modelo.StatusReserva;

/**
 * Acesso à tabela RESERVA. A inserção participa de uma transação externa
 * (junto da baixa de vaga em VIAGEM), por isso recebe a {@link Connection}.
 */
public class ReservaDAO {

    /** Insere a reserva usando a conexão da transação em curso. Devolve o id. */
    public int inserir(Connection con, Reserva r) throws SQLException {
        String sql = "INSERT INTO RESERVA (id_viagem, id_usuario, status) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID_RESERVA"})) {
            ps.setInt(1, r.getIdViagem());
            ps.setInt(2, r.getIdUsuario());
            ps.setString(3, r.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    r.setId(rs.getInt(1));
                    return r.getId();
                }
            }
            throw new DaoException("Falha ao obter id da reserva.");
        }
    }

    public boolean existe(int idViagem, int idUsuario) {
        String sql = "SELECT 1 FROM RESERVA WHERE id_viagem = ? AND id_usuario = ? "
                   + "AND status <> 'CANCELADA'";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idViagem);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao verificar reserva existente.", e);
        }
    }

    public List<Reserva> listarPorUsuario(int idUsuario) {
        String sql = "SELECT * FROM RESERVA WHERE id_usuario = ? ORDER BY data_reserva DESC";
        List<Reserva> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar reservas.", e);
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getInt("id_reserva"));
        r.setIdViagem(rs.getInt("id_viagem"));
        r.setIdUsuario(rs.getInt("id_usuario"));
        r.setDataReserva(rs.getDate("data_reserva").toLocalDate());
        r.setStatus(StatusReserva.de(rs.getString("status")));
        return r;
    }
}
