package orbita.servico;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de senha com <b>PBKDF2-HMAC-SHA256</b> e salt aleatório por usuário
 * (regra imutável 1: senha nunca em texto puro).
 *
 * <p>Formato armazenado em USUARIO.senha_hash:
 * {@code pbkdf2$<iteracoes>$<saltBase64>$<hashBase64>}.
 */
public class SenhaService {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 120_000;
    private static final int TAM_SALT = 16;   // bytes
    private static final int TAM_HASH = 256;  // bits

    private final SecureRandom random = new SecureRandom();

    public String gerarHash(String senha) {
        byte[] salt = new byte[TAM_SALT];
        random.nextBytes(salt);
        byte[] hash = pbkdf2(senha.toCharArray(), salt, ITERACOES, TAM_HASH);
        return "pbkdf2$" + ITERACOES + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /** Verifica a senha contra o hash armazenado (comparação em tempo constante). */
    public boolean verificar(String senha, String hashArmazenado) {
        if (senha == null || hashArmazenado == null) {
            return false;
        }
        String[] partes = hashArmazenado.split("\\$");
        if (partes.length != 4 || !"pbkdf2".equals(partes[0])) {
            return false;
        }
        try {
            int iteracoes = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            byte[] calculado = pbkdf2(senha.toCharArray(), salt, iteracoes, esperado.length * 8);
            return MessageDigest.isEqual(esperado, calculado);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private byte[] pbkdf2(char[] senha, byte[] salt, int iteracoes, int bits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, bits);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new SegurancaException("Falha ao calcular hash da senha.", e);
        }
    }
}
