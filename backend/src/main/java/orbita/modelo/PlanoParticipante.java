package orbita.modelo;

/** Participação de um usuário em um plano de amigos. */
public class PlanoParticipante {

    public static final String ORGANIZADOR = "ORGANIZADOR";
    public static final String PARTICIPANTE = "PARTICIPANTE";

    private int idPost;
    private int idUsuario;
    private String papel = PARTICIPANTE;
    private String usuarioNome; // derivado (join), para exibição

    public PlanoParticipante() {
    }

    public PlanoParticipante(int idPost, int idUsuario, String papel) {
        this.idPost = idPost;
        this.idUsuario = idUsuario;
        this.papel = papel;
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

    public String getPapel() {
        return papel;
    }

    public void setPapel(String papel) {
        this.papel = papel;
    }

    public String getUsuarioNome() {
        return usuarioNome;
    }

    public void setUsuarioNome(String usuarioNome) {
        this.usuarioNome = usuarioNome;
    }
}
