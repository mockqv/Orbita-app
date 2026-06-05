package orbita.modelo;

/** Post de notícia / evento astronômico. Ação: "Ver mais". */
public class PostNoticia extends Post {

    private String fonte;
    private String url;
    private String categoriaNoticia; // astronômico / mercado / evento

    @Override
    public TipoPost getTipo() {
        return TipoPost.NOTICIA;
    }

    @Override
    public String acaoPrimaria() {
        return "Ver mais";
    }

    public String getFonte() {
        return fonte;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCategoriaNoticia() {
        return categoriaNoticia;
    }

    public void setCategoriaNoticia(String categoriaNoticia) {
        this.categoriaNoticia = categoriaNoticia;
    }
}
