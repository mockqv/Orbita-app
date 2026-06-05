package orbita.modelo;

/** Companhia operadora das viagens. */
public class Companhia {

    private int id;
    private String nome;
    private String frota;
    private Integer anoFundacao;
    private boolean verificada;

    public Companhia() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getFrota() {
        return frota;
    }

    public void setFrota(String frota) {
        this.frota = frota;
    }

    public Integer getAnoFundacao() {
        return anoFundacao;
    }

    public void setAnoFundacao(Integer anoFundacao) {
        this.anoFundacao = anoFundacao;
    }

    public boolean isVerificada() {
        return verificada;
    }

    public void setVerificada(boolean verificada) {
        this.verificada = verificada;
    }

    @Override
    public String toString() {
        return nome + (verificada ? " ✔" : "");
    }
}
