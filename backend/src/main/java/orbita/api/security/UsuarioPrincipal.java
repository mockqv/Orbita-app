package orbita.api.security;

import orbita.modelo.Perfil;
import orbita.modelo.Usuario;

/**
 * Identidade do usuário autenticado, reconstruída a partir do JWT em cada
 * requisição (sem ida ao banco). Disponível nos controllers via
 * {@code @AuthenticationPrincipal}.
 */
public record UsuarioPrincipal(int id, String nome, String email, Perfil perfil, boolean verificado) {

    /** Reconstrói um {@link Usuario} mínimo para os serviços que o exigem. */
    public Usuario paraUsuario() {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome(nome);
        u.setEmail(email);
        u.setPerfil(perfil);
        u.setVerificado(verificado);
        return u;
    }
}
