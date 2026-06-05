package orbita.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Credencial ("carteira espacial") — 1:1 com {@link Usuario}.
 *
 * <p>Os campos com sufixo {@code Cif} guardam o texto <b>cifrado</b>
 * (regra imutável 1). A decifragem só acontece sob demanda no serviço,
 * nunca é persistida em texto puro.
 */
public class Credencial {

    private int id;
    private int idUsuario;
    private String codigo;
    private boolean profissional;
    private LocalDate validade;
    private StatusCredencial status = StatusCredencial.PENDENTE;

    // Campos sensíveis, sempre cifrados (AES-GCM Base64).
    private String docIdentidadeCif;
    private String aptidaoMedicaCif;
    private String contatoEmergenciaCif;

    private final List<Categoria> categoriasAutorizadas = new ArrayList<>();

    /** Vencida = validade no passado. */
    public boolean vencida() {
        return validade != null && validade.isBefore(LocalDate.now());
    }

    /** Válida = ATIVA e dentro da validade (parte da regra de reserva). */
    public boolean valida() {
        return status == StatusCredencial.ATIVA && !vencida();
    }

    /**
     * Esta credencial autoriza a categoria informada?
     * Precisa estar entre as autorizadas e, se a categoria exige
     * profissional, a credencial precisa ser profissional.
     */
    public boolean autoriza(Categoria categoria) {
        boolean naLista = categoriasAutorizadas.stream()
                .anyMatch(c -> c.getId() == categoria.getId());
        if (!naLista) {
            return false;
        }
        return !categoria.isExigeProfissional() || profissional;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public boolean isProfissional() {
        return profissional;
    }

    public void setProfissional(boolean profissional) {
        this.profissional = profissional;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }

    public StatusCredencial getStatus() {
        return status;
    }

    public void setStatus(StatusCredencial status) {
        this.status = status;
    }

    public String getDocIdentidadeCif() {
        return docIdentidadeCif;
    }

    public void setDocIdentidadeCif(String docIdentidadeCif) {
        this.docIdentidadeCif = docIdentidadeCif;
    }

    public String getAptidaoMedicaCif() {
        return aptidaoMedicaCif;
    }

    public void setAptidaoMedicaCif(String aptidaoMedicaCif) {
        this.aptidaoMedicaCif = aptidaoMedicaCif;
    }

    public String getContatoEmergenciaCif() {
        return contatoEmergenciaCif;
    }

    public void setContatoEmergenciaCif(String contatoEmergenciaCif) {
        this.contatoEmergenciaCif = contatoEmergenciaCif;
    }

    public List<Categoria> getCategoriasAutorizadas() {
        return categoriasAutorizadas;
    }
}
