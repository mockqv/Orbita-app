package orbita.modelo;

/** Curtida (relação usuário–post). */
public class Curtida {

    private int idPost;
    private int idUsuario;

    public Curtida() {
    }

    public Curtida(int idPost, int idUsuario) {
        this.idPost = idPost;
        this.idUsuario = idUsuario;
    }

    public int getIdPost() {
        return idPost;
    }

    public void setIdPost(int idPost) {
        this.idPost = idPost;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }
}
