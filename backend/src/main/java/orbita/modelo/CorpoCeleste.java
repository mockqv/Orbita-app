package orbita.modelo;

/**
 * Corpo celeste de destino. Classe-base abstrata da hierarquia
 * (CLAUDE.md): {@link Planeta}, {@link Satelite} e {@link EstacaoOrbital}.
 *
 * <p>Guarda os dados reais usados na ficha do destino (gravidade,
 * distância, temperatura, duração do dia). O comportamento específico
 * de cada tipo é exposto via {@link #getTipo()} e {@link #classificacao()}
 * (polimorfismo).
 */
public abstract class CorpoCeleste {

    /** Gravidade da Terra (m/s²) para cálculo de gravidade relativa. */
    public static final double GRAVIDADE_TERRA = 9.80665;

    private int id;
    private String nome;
    private double gravidade;     // m/s²
    private long distanciaKm;
    private double tempMediaC;
    private double duracaoDiaH;
    private String descricao;

    protected CorpoCeleste() {
    }

    protected CorpoCeleste(int id, String nome, double gravidade, long distanciaKm,
                           double tempMediaC, double duracaoDiaH, String descricao) {
        this.id = id;
        this.nome = nome;
        this.gravidade = gravidade;
        this.distanciaKm = distanciaKm;
        this.tempMediaC = tempMediaC;
        this.duracaoDiaH = duracaoDiaH;
        this.descricao = descricao;
    }

    /** Discriminador persistido (CORPO_CELESTE.tipo). */
    public abstract TipoCorpo getTipo();

    /** Rótulo legível e específico do subtipo (ex.: "Satélite natural"). */
    public abstract String classificacao();

    /** Gravidade em múltiplos da gravidade terrestre (ex.: 0.17 g na Lua). */
    public double gravidadeRelativaTerra() {
        return gravidade / GRAVIDADE_TERRA;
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

    public double getGravidade() {
        return gravidade;
    }

    public void setGravidade(double gravidade) {
        this.gravidade = gravidade;
    }

    public long getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(long distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    public double getTempMediaC() {
        return tempMediaC;
    }

    public void setTempMediaC(double tempMediaC) {
        this.tempMediaC = tempMediaC;
    }

    public double getDuracaoDiaH() {
        return duracaoDiaH;
    }

    public void setDuracaoDiaH(double duracaoDiaH) {
        this.duracaoDiaH = duracaoDiaH;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return nome + " (" + classificacao() + ")";
    }
}
