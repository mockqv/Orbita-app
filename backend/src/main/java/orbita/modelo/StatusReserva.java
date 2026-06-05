package orbita.modelo;

/** Situação de uma reserva. */
public enum StatusReserva {
    CONFIRMADA,
    PENDENTE,
    CANCELADA;

    public static StatusReserva de(String valor) {
        return valor == null || valor.isBlank() ? null : valueOf(valor.trim().toUpperCase());
    }
}
