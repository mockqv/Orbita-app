package orbita.modelo;

/** Categoria de viagem (Suborbital, Orbital, Lunar, Interplanetária). */
public class Categoria {

    private int id;
    private String nome;
    private String descricao;
    private boolean exigeProfissional;

    public Categoria() {
    }

    public Categoria(int id, String nome) {
        this.id = id;
        this.nome = nome;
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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isExigeProfissional() {
        return exigeProfissional;
    }

    public void setExigeProfissional(boolean exigeProfissional) {
        this.exigeProfissional = exigeProfissional;
    }

    @Override
    public String toString() {
        return nome + (exigeProfissional ? " (profissional)" : "");
    }
}
