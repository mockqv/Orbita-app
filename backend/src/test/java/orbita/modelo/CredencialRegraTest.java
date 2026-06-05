package orbita.modelo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Valida a regra imutável 2 (autorização da credencial), no nível do modelo:
 * validade/status e autorização por categoria, incluindo a exigência de
 * credencial profissional.
 */
class CredencialRegraTest {

    private Categoria categoria(int id, String nome, boolean exigeProfissional) {
        Categoria c = new Categoria(id, nome);
        c.setExigeProfissional(exigeProfissional);
        return c;
    }

    @Test
    void validaQuandoAtivaEDentroDaValidade() {
        Credencial c = new Credencial();
        c.setStatus(StatusCredencial.ATIVA);
        c.setValidade(LocalDate.now().plusDays(30));
        assertTrue(c.valida());
    }

    @Test
    void invalidaQuandoVencida() {
        Credencial c = new Credencial();
        c.setStatus(StatusCredencial.ATIVA);
        c.setValidade(LocalDate.now().minusDays(1));
        assertTrue(c.vencida());
        assertFalse(c.valida());
    }

    @Test
    void invalidaQuandoNaoAtiva() {
        Credencial c = new Credencial();
        c.setStatus(StatusCredencial.PENDENTE);
        c.setValidade(LocalDate.now().plusYears(1));
        assertFalse(c.valida());
    }

    @Test
    void autorizaCategoriaPresenteNaLista() {
        Categoria lunar = categoria(3, "Lunar", false);
        Credencial c = new Credencial();
        c.getCategoriasAutorizadas().add(lunar);
        assertTrue(c.autoriza(lunar));
    }

    @Test
    void naoAutorizaCategoriaForaDaLista() {
        Credencial c = new Credencial();
        c.getCategoriasAutorizadas().add(categoria(1, "Suborbital", false));
        assertFalse(c.autoriza(categoria(3, "Lunar", false)));
    }

    @Test
    void categoriaProfissionalExigeCredencialProfissional() {
        Categoria interplanetaria = categoria(4, "Interplanetária", true);

        Credencial naoProfissional = new Credencial();
        naoProfissional.getCategoriasAutorizadas().add(interplanetaria);
        naoProfissional.setProfissional(false);
        assertFalse(naoProfissional.autoriza(interplanetaria),
                "sem credencial profissional, categoria profissional deve ser negada");

        Credencial profissional = new Credencial();
        profissional.getCategoriasAutorizadas().add(interplanetaria);
        profissional.setProfissional(true);
        assertTrue(profissional.autoriza(interplanetaria));
    }
}
