package orbita.modelo;

/** Post de missão profissional (com selo verificado). Ação: "Enviar bilhete". */
public class PostMissao extends Post {

    private Integer idCompanhia;
    private Integer idViagem;   // opcional: aponta para a viagem ligada
    private int vagas;
    private boolean verificada;

    @Override
    public TipoPost getTipo() {
        return TipoPost.MISSAO;
    }

    @Override
    public String acaoPrimaria() {
        return "Enviar bilhete";
    }

    public Integer getIdCompanhia() {
        return idCompanhia;
    }

    public void setIdCompanhia(Integer idCompanhia) {
        this.idCompanhia = idCompanhia;
    }

    public Integer getIdViagem() {
        return idViagem;
    }

    public void setIdViagem(Integer idViagem) {
        this.idViagem = idViagem;
    }

    public int getVagas() {
        return vagas;
    }

    public void setVagas(int vagas) {
        this.vagas = vagas;
    }

    public boolean isVerificada() {
        return verificada;
    }

    public void setVerificada(boolean verificada) {
        this.verificada = verificada;
    }
}
