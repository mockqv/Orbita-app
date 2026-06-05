package orbita.servico;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import orbita.config.Config;

/**
 * Criptografia simétrica dos campos sensíveis da credencial (regra imutável 1).
 *
 * <p>Usa <b>AES-GCM</b> (confidencialidade + autenticação). Para cada cifragem
 * gera um IV aleatório de 12 bytes, que é prefixado ao texto cifrado; o conjunto
 * é codificado em Base64 para caber em VARCHAR2. A chave vem de fora do banco
 * (variável de ambiente ou config), nunca do código nem do esquema.
 */
public class CriptografiaService {

    private static final String TRANSFORMACAO = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecretKeySpec chave;
    private final SecureRandom random = new SecureRandom();

    /** @param chaveBytes 16, 24 ou 32 bytes (AES-128/192/256). */
    public CriptografiaService(byte[] chaveBytes) {
        if (chaveBytes == null
                || (chaveBytes.length != 16 && chaveBytes.length != 24 && chaveBytes.length != 32)) {
            throw new IllegalArgumentException("Chave AES deve ter 16, 24 ou 32 bytes.");
        }
        this.chave = new SecretKeySpec(chaveBytes, "AES");
    }

    /** Cria o serviço a partir da chave Base64 configurada em {@code orbita.crypto.key}. */
    public static CriptografiaService apartirDaConfig() {
        try {
            byte[] bytes = Base64.getDecoder().decode(Config.cryptoKey());
            return new CriptografiaService(bytes);
        } catch (IllegalArgumentException e) {
            throw new SegurancaException(
                "orbita.crypto.key inválida: precisa ser Base64 de 16/24/32 bytes. "
                + "Gere uma com 'mvn -q exec:java -Dexec.mainClass=orbita.config.GerarChave'.", e);
        }
    }

    /** Cifra um texto; devolve Base64 (IV + ciphertext). {@code null} -> {@code null}. */
    public String cifrar(String textoPuro) {
        if (textoPuro == null) {
            return null;
        }
        try {
            byte[] iv = new byte[IV_BYTES];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMACAO);
            cipher.init(Cipher.ENCRYPT_MODE, chave, new GCMParameterSpec(TAG_BITS, iv));
            byte[] cifrado = cipher.doFinal(textoPuro.getBytes(StandardCharsets.UTF_8));

            byte[] saida = new byte[iv.length + cifrado.length];
            System.arraycopy(iv, 0, saida, 0, iv.length);
            System.arraycopy(cifrado, 0, saida, iv.length, cifrado.length);
            return Base64.getEncoder().encodeToString(saida);
        } catch (GeneralSecurityException e) {
            throw new SegurancaException("Falha ao cifrar dado sensível.", e);
        }
    }

    /** Decifra um Base64 (IV + ciphertext) gerado por {@link #cifrar}. */
    public String decifrar(String base64) {
        if (base64 == null) {
            return null;
        }
        try {
            byte[] entrada = Base64.getDecoder().decode(base64);
            byte[] iv = Arrays.copyOfRange(entrada, 0, IV_BYTES);
            byte[] cifrado = Arrays.copyOfRange(entrada, IV_BYTES, entrada.length);
            Cipher cipher = Cipher.getInstance(TRANSFORMACAO);
            cipher.init(Cipher.DECRYPT_MODE, chave, new GCMParameterSpec(TAG_BITS, iv));
            return new String(cipher.doFinal(cifrado), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new SegurancaException("Falha ao decifrar dado sensível (chave incorreta?).", e);
        }
    }
}
