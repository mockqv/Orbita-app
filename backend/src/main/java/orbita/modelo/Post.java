package orbita.modelo;

import java.time.LocalDateTime;

/**
 * Post do feed. Classe-base abstrata da hierarquia (CLAUDE.md):
 * {@link PostNoticia}, {@link PostMissao} e {@link PostPlano}.
 *
 * <p>Cada subtipo define sua {@link #acaoPrimaria()} — o rótulo do botão
 * que aparece no card e no detalhe ("Ver mais", "Enviar bilhete", "Entrar").
 */
public abstract class Post {

    private int id;
    private String titulo;
    private String texto;
    private LocalDateTime dataPub;
    private Integer idAutor;   // null = post do sistema
    private Integer idCorpo;   // opcional: o post "aponta" para um corpo celeste
    private String imagemUrl;

    // Contadores derivados (CURTIDA / COMENTARIO); preenchidos na leitura.
    private int curtidas;
    private int comentarios;

    protected Post() {
    }

    /** Discriminador persistido (POST.tipo). */
    public abstract TipoPost getTipo();

    /** Rótulo da ação principal do card/detalhe (polimorfismo). */
    public abstract String acaoPrimaria();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public LocalDateTime getDataPub() {
        return dataPub;
    }

    public void setDataPub(LocalDateTime dataPub) {
        this.dataPub = dataPub;
    }

    public Integer getIdAutor() {
        return idAutor;
    }

    public void setIdAutor(Integer idAutor) {
        this.idAutor = idAutor;
    }

    public boolean doSistema() {
        return idAutor == null;
    }

    public Integer getIdCorpo() {
        return idCorpo;
    }

    public void setIdCorpo(Integer idCorpo) {
        this.idCorpo = idCorpo;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public int getCurtidas() {
        return curtidas;
    }

    public void setCurtidas(int curtidas) {
        this.curtidas = curtidas;
    }

    public int getComentarios() {
        return comentarios;
    }

    public void setComentarios(int comentarios) {
        this.comentarios = comentarios;
    }
}
