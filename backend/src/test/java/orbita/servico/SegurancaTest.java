package orbita.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;

import org.junit.jupiter.api.Test;

/** Valida a regra imutável 1: criptografia dos dados sensíveis e hash de senha. */
class SegurancaTest {

    private static byte[] chave256() {
        byte[] k = new byte[32];
        new SecureRandom().nextBytes(k);
        return k;
    }

    @Test
    void cifrarEDecifrarPreservaOTexto() {
        CriptografiaService cripto = new CriptografiaService(chave256());
        String original = "RG 12.345.678-9";
        String cifrado = cripto.cifrar(original);

        assertNotEquals(original, cifrado, "o texto cifrado não pode ser igual ao puro");
        assertEquals(original, cripto.decifrar(cifrado), "decifrar deve recuperar o original");
    }

    @Test
    void cifragemUsaIvAleatorio() {
        CriptografiaService cripto = new CriptografiaService(chave256());
        assertNotEquals(cripto.cifrar("mesmo dado"), cripto.cifrar("mesmo dado"),
                "mesmo texto deve gerar cifrados diferentes (IV aleatório)");
    }

    @Test
    void decifrarComChaveErradaFalha() {
        String cifrado = new CriptografiaService(chave256()).cifrar("segredo");
        CriptografiaService outra = new CriptografiaService(chave256());
        assertThrows(SegurancaException.class, () -> outra.decifrar(cifrado));
    }

    @Test
    void chaveComTamanhoInvalidoEhRejeitada() {
        assertThrows(IllegalArgumentException.class, () -> new CriptografiaService(new byte[10]));
    }

    @Test
    void senhaViraHashEhVerificavel() {
        SenhaService senha = new SenhaService();
        String hash = senha.gerarHash("orbita123");

        assertNotEquals("orbita123", hash, "a senha nunca deve ser guardada em texto puro");
        assertTrue(hash.startsWith("pbkdf2$"));
        assertTrue(senha.verificar("orbita123", hash));
        assertFalse(senha.verificar("senhaErrada", hash));
    }

    @Test
    void hashUsaSaltPorUsuario() {
        SenhaService senha = new SenhaService();
        assertNotEquals(senha.gerarHash("igual"), senha.gerarHash("igual"),
                "mesma senha deve gerar hashes diferentes (salt aleatório)");
    }
}
