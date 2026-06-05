package orbita.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Viagem (pacote da agência). É <b>independente do feed</b> (regra 3):
 * existe por si só; um {@link Post} apenas aponta para ela.
 *
 * <p>Os objetos {@code corpo}, {@code companhia} e {@code categoria} são
 * carregados sob demanda (join) para exibição na ficha.
 */
public class Viagem {

    private int id;
    private int idCorpo;
    private int idCompanhia;
    private int idCategoria;
    private Perfil tipo;
    private LocalDate dataPartida;
    private int duracaoDias;
    private BigDecimal preco;
    private int vagasTotal;
    private int vagasDisponiveis;
    private StatusViagem status = StatusViagem.ABERTA;
    private String imagemUrl;

    private CorpoCeleste corpo;
    private Companhia companhia;
    private Categoria categoria;

    public boolean temVaga() {
        return status == StatusViagem.ABERTA && vagasDisponiveis > 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCorpo() {
        return idCorpo;
    }

    public void setIdCorpo(int idCorpo) {
        this.idCorpo = idCorpo;
    }

    public int getIdCompanhia() {
        return idCompanhia;
    }

    public void setIdCompanhia(int idCompanhia) {
        this.idCompanhia = idCompanhia;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Perfil getTipo() {
        return tipo;
    }

    public void setTipo(Perfil tipo) {
        this.tipo = tipo;
    }

    public LocalDate getDataPartida() {
        return dataPartida;
    }

    public void setDataPartida(LocalDate dataPartida) {
        this.dataPartida = dataPartida;
    }

    public int getDuracaoDias() {
        return duracaoDias;
    }

    public void setDuracaoDias(int duracaoDias) {
        this.duracaoDias = duracaoDias;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public int getVagasTotal() {
        return vagasTotal;
    }

    public void setVagasTotal(int vagasTotal) {
        this.vagasTotal = vagasTotal;
    }

    public int getVagasDisponiveis() {
        return vagasDisponiveis;
    }

    public void setVagasDisponiveis(int vagasDisponiveis) {
        this.vagasDisponiveis = vagasDisponiveis;
    }

    public StatusViagem getStatus() {
        return status;
    }

    public void setStatus(StatusViagem status) {
        this.status = status;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public CorpoCeleste getCorpo() {
        return corpo;
    }

    public void setCorpo(CorpoCeleste corpo) {
        this.corpo = corpo;
    }

    public Companhia getCompanhia() {
        return companhia;
    }

    public void setCompanhia(Companhia companhia) {
        this.companhia = companhia;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
