package orbita.servico;

import java.util.Optional;

import orbita.dao.UsuarioDAO;
import orbita.modelo.Perfil;
import orbita.modelo.Usuario;

/** Login e cadastro de usuários (senha sempre via {@link SenhaService}). */
public class AutenticacaoService {

    private final UsuarioDAO usuarioDAO;
    private final SenhaService senhaService;

    public AutenticacaoService() {
        this(new UsuarioDAO(), new SenhaService());
    }

    public AutenticacaoService(UsuarioDAO usuarioDAO, SenhaService senhaService) {
        this.usuarioDAO = usuarioDAO;
        this.senhaService = senhaService;
    }

    /** Devolve o usuário se e-mail existir e a senha conferir. */
    public Optional<Usuario> autenticar(String email, String senha) {
        return usuarioDAO.buscarPorEmail(email)
                .filter(u -> senhaService.verificar(senha, u.getSenhaHash()));
    }

    /** Cadastra um novo usuário com senha em hash. */
    public Usuario registrar(String nome, String email, String senha, Perfil perfil) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Informe o nome.");
        }
        if (email == null || !email.contains("@")) {
            throw new RegraNegocioException("E-mail inválido.");
        }
        if (senha == null || senha.length() < 6) {
            throw new RegraNegocioException("A senha deve ter ao menos 6 caracteres.");
        }
        if (perfil == null) {
            throw new RegraNegocioException("Escolha o perfil (lazer ou trabalho).");
        }
        if (usuarioDAO.existeEmail(email)) {
            throw new RegraNegocioException("Já existe uma conta com este e-mail.");
        }
        Usuario u = new Usuario(nome.trim(), email.trim().toLowerCase(),
                senhaService.gerarHash(senha), perfil);
        usuarioDAO.inserir(u);
        return u;
    }

    public void atualizarPerfil(Usuario u, Perfil novoPerfil) {
        u.setPerfil(novoPerfil);
        usuarioDAO.atualizar(u);
    }
}
