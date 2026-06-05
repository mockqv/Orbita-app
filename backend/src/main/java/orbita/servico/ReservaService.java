package orbita.servico;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import orbita.dao.ConnectionFactory;
import orbita.dao.CredencialDAO;
import orbita.dao.DaoException;
import orbita.dao.ReservaDAO;
import orbita.dao.ViagemDAO;
import orbita.modelo.Categoria;
import orbita.modelo.Credencial;
import orbita.modelo.Reserva;
import orbita.modelo.StatusCredencial;
import orbita.modelo.Usuario;
import orbita.modelo.Viagem;

/**
 * Regras de reserva (regra imutável 2): uma reserva só é permitida se o
 * usuário tem credencial válida (ATIVA e dentro da validade) que autorize a
 * categoria da viagem; categorias com {@code exige_profissional = S} exigem
 * credencial profissional.
 *
 * <p>A confirmação é feita em transação: baixa de vaga em VIAGEM + inserção
 * em RESERVA, tudo ou nada.
 */
public class ReservaService {

    private final CredencialDAO credencialDAO;
    private final ReservaDAO reservaDAO;
    private final ViagemDAO viagemDAO;

    public ReservaService() {
        this(new CredencialDAO(), new ReservaDAO(), new ViagemDAO());
    }

    public ReservaService(CredencialDAO credencialDAO, ReservaDAO reservaDAO, ViagemDAO viagemDAO) {
        this.credencialDAO = credencialDAO;
        this.reservaDAO = reservaDAO;
        this.viagemDAO = viagemDAO;
    }

    /** Avalia, sem efeitos colaterais, se o usuário pode reservar a viagem. */
    public MotivoReserva avaliar(Usuario usuario, Viagem viagem) {
        if (!viagem.temVaga()) {
            return MotivoReserva.SEM_VAGA;
        }
        if (reservaDAO.existe(viagem.getId(), usuario.getId())) {
            return MotivoReserva.JA_RESERVADA;
        }
        Optional<Credencial> oc = credencialDAO.buscarPorUsuario(usuario.getId());
        if (oc.isEmpty()) {
            return MotivoReserva.SEM_CREDENCIAL;
        }
        Credencial c = oc.get();
        if (c.getStatus() != StatusCredencial.ATIVA) {
            return MotivoReserva.CREDENCIAL_INATIVA;
        }
        if (c.vencida()) {
            return MotivoReserva.CREDENCIAL_VENCIDA;
        }
        Categoria categoria = viagem.getCategoria();
        boolean autorizadaNaLista = c.getCategoriasAutorizadas().stream()
                .anyMatch(cat -> cat.getId() == categoria.getId());
        if (!autorizadaNaLista) {
            return MotivoReserva.CATEGORIA_NAO_AUTORIZADA;
        }
        if (categoria.isExigeProfissional() && !c.isProfissional()) {
            return MotivoReserva.EXIGE_PROFISSIONAL;
        }
        return MotivoReserva.LIBERADA;
    }

    /**
     * Confirma a reserva se a regra permitir. Em transação: decrementa a vaga
     * e grava a reserva. Lança {@link RegraNegocioException} se bloqueada.
     */
    public Reserva reservar(Usuario usuario, Viagem viagem) {
        MotivoReserva motivo = avaliar(usuario, viagem);
        if (!motivo.liberada()) {
            throw new RegraNegocioException(motivo.getDescricao());
        }
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                viagemDAO.decrementarVaga(con, viagem.getId());
                Reserva reserva = new Reserva(viagem.getId(), usuario.getId());
                reservaDAO.inserir(con, reserva);
                con.commit();
                // reflete a baixa de vaga no objeto em memória
                viagem.setVagasDisponiveis(viagem.getVagasDisponiveis() - 1);
                return reserva;
            } catch (SQLException | DaoException e) {
                con.rollback();
                if (e instanceof DaoException de) {
                    throw new RegraNegocioException(de.getMessage());
                }
                throw new DaoException("Erro ao confirmar reserva.", e);
            }
        } catch (SQLException e) {
            throw new DaoException("Erro de transação ao reservar.", e);
        }
    }

    /** "Minhas viagens": reservas do usuário já com a viagem carregada. */
    public List<Reserva> minhasViagens(int idUsuario) {
        List<Reserva> reservas = reservaDAO.listarPorUsuario(idUsuario);
        for (Reserva r : reservas) {
            viagemDAO.buscarPorId(r.getIdViagem()).ifPresent(r::setViagem);
        }
        return reservas;
    }
}
