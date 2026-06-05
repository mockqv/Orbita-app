package orbita.modelo;

/** Aresta do grafo social (usuário → amigo). */
public class Amizade {

    public static final String PENDENTE = "PENDENTE";
    public static final String ACEITO = "ACEITO";

    private int idUsuario;
    private int idAmigo;
    private String status = PENDENTE;

    public Amizade() {
    }

    public Amizade(int idUsuario, int idAmigo, String status) {
        this.idUsuario = idUsuario;
        this.idAmigo = idAmigo;
        this.status = status;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdAmigo() {
        return idAmigo;
    }

    public void setIdAmigo(int idAmigo) {
        this.idAmigo = idAmigo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
