package orbita.config;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utilitário de linha de comando para gerar uma chave AES-256 (32 bytes)
 * codificada em Base64, para colar em {@code orbita.crypto.key}.
 *
 * <p>Uso: {@code mvn -q exec:java -Dexec.mainClass=orbita.config.GerarChave}
 */
public final class GerarChave {

    private GerarChave() {
    }

    public static void main(String[] args) {
        byte[] chave = new byte[32]; // 256 bits
        new SecureRandom().nextBytes(chave);
        String base64 = Base64.getEncoder().encodeToString(chave);
        System.out.println();
        System.out.println("Chave AES-256 (Base64) — copie para orbita.crypto.key:");
        System.out.println(base64);
        System.out.println();
        System.out.println("Lembre: guarde fora do versionamento (regra imutável 6).");
    }
}
