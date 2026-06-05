package orbita.modelo;

import java.time.LocalDateTime;

/** Comentário em um post. */
public class Comentario {

    private int id;
    private int idPost;
    private int idUsuario;
    private String texto;
    private LocalDateTime data;
    private String autorNome; // derivado (join), para exibição

    public Comentario() {
    }

    public Comentario(int idPost, int idUsuario, String texto) {
        this.idPost = idPost;
        this.idUsuario = idUsuario;
        this.texto = texto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public String getAutorNome() {
        return autorNome;
    }

    public void setAutorNome(String autorNome) {
        this.autorNome = autorNome;
    }
}
