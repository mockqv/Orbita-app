package orbita.modelo;

import java.time.LocalDate;

/** Reserva de um usuário em uma viagem. */
public class Reserva {

    private int id;
    private int idViagem;
    private int idUsuario;
    private LocalDate dataReserva;
    private StatusReserva status = StatusReserva.CONFIRMADA;

    /** Viagem associada (opcional, carregada para exibição). */
    private Viagem viagem;

    public Reserva() {
    }

    public Reserva(int idViagem, int idUsuario) {
        this.idViagem = idViagem;
        this.idUsuario = idUsuario;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdViagem() {
        return idViagem;
    }

    public void setIdViagem(int idViagem) {
        this.idViagem = idViagem;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }

    public void setDataReserva(LocalDate dataReserva) {
        this.dataReserva = dataReserva;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = status;
    }

    public Viagem getViagem() {
        return viagem;
    }

    public void setViagem(Viagem viagem) {
        this.viagem = viagem;
    }
}
