package orbita.modelo;

/** Satélite natural (ex.: Lua). Subtipo de {@link CorpoCeleste}. */
public class Satelite extends CorpoCeleste {

    private String planetaOrbitado;

    public Satelite() {
    }

    public Satelite(int id, String nome, double gravidade, long distanciaKm,
                    double tempMediaC, double duracaoDiaH, String descricao) {
        super(id, nome, gravidade, distanciaKm, tempMediaC, duracaoDiaH, descricao);
    }

    @Override
    public TipoCorpo getTipo() {
        return TipoCorpo.SATELITE;
    }

    @Override
    public String classificacao() {
        return "Satélite natural";
    }

    public String getPlanetaOrbitado() {
        return planetaOrbitado;
    }

    public void setPlanetaOrbitado(String planetaOrbitado) {
        this.planetaOrbitado = planetaOrbitado;
    }
}
