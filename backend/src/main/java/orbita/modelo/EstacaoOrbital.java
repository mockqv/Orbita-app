package orbita.modelo;

/** Estação orbital (ex.: Estação Órbita Baixa). Subtipo de {@link CorpoCeleste}. */
public class EstacaoOrbital extends CorpoCeleste {

    private String operadora;
    private int capacidade;

    public EstacaoOrbital() {
    }

    public EstacaoOrbital(int id, String nome, double gravidade, long distanciaKm,
                          double tempMediaC, double duracaoDiaH, String descricao) {
        super(id, nome, gravidade, distanciaKm, tempMediaC, duracaoDiaH, descricao);
    }

    @Override
    public TipoCorpo getTipo() {
        return TipoCorpo.ESTACAO;
    }

    @Override
    public String classificacao() {
        return "Estação orbital";
    }

    public String getOperadora() {
        return operadora;
    }

    public void setOperadora(String operadora) {
        this.operadora = operadora;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(int capacidade) {
        this.capacidade = capacidade;
    }
}
