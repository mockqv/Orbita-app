package orbita.api.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import orbita.config.Config;
import orbita.modelo.Perfil;
import orbita.modelo.Usuario;

/**
 * Emite e valida JWT (HS256) para a persistência de sessão.
 *
 * <p>O segredo vem de {@code orbita.jwt.secret} (ou, na ausência, deriva de
 * {@code orbita.crypto.key}) — sempre de fora do código (regra imutável 6).
 * O segredo é normalizado para 32 bytes via SHA-256.
 */
@Service
public class JwtService {

    private static final long VALIDADE_MS = 8 * 60 * 60 * 1000L; // 8 horas

    private final SecretKey chave;

    public JwtService() {
        String segredo = Config.get("orbita.jwt.secret", Config.cryptoKey());
        this.chave = Keys.hmacShaKeyFor(sha256(segredo));
    }

    public String gerarToken(Usuario u) {
        Date agora = new Date();
        return Jwts.builder()
                .subject(String.valueOf(u.getId()))
                .claim("nome", u.getNome())
                .claim("email", u.getEmail())
                .claim("perfil", u.getPerfil().name())
                .claim("verificado", u.isVerificado())
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + VALIDADE_MS))
                .signWith(chave)
                .compact();
    }

    /** Valida a assinatura/validade e devolve o principal, ou {@code null} se inválido. */
    public UsuarioPrincipal validar(String token) {
        try {
            Claims c = Jwts.parser().verifyWith(chave).build()
                    .parseSignedClaims(token).getPayload();
            return new UsuarioPrincipal(
                    Integer.parseInt(c.getSubject()),
                    c.get("nome", String.class),
                    c.get("email", String.class),
                    Perfil.de(c.get("perfil", String.class)),
                    Boolean.TRUE.equals(c.get("verificado", Boolean.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    private static byte[] sha256(String s) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
