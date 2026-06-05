package orbita.modelo;

/** Planeta (ex.: Marte). Subtipo de {@link CorpoCeleste}. */
public class Planeta extends CorpoCeleste {

    private int numeroLuas;

    public Planeta() {
    }

    public Planeta(int id, String nome, double gravidade, long distanciaKm,
                   double tempMediaC, double duracaoDiaH, String descricao) {
        super(id, nome, gravidade, distanciaKm, tempMediaC, duracaoDiaH, descricao);
    }

    @Override
    public TipoCorpo getTipo() {
        return TipoCorpo.PLANETA;
    }

    @Override
    public String classificacao() {
        return "Planeta";
    }

    public int getNumeroLuas() {
        return numeroLuas;
    }

    public void setNumeroLuas(int numeroLuas) {
        this.numeroLuas = numeroLuas;
    }
}
