package br.com.jajoguei.service;

import br.com.jajoguei.dto.UsuarioAutenticado;
import br.com.jajoguei.model.Permissao;
import br.com.jajoguei.model.Usuario;
import br.com.jajoguei.repository.UsuarioRepository;
import java.util.Locale;
import java.util.Objects;

public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public Usuario cadastrar(
            String nome,
            String apelido,
            String email,
            String senha,
            String confirmacaoSenha,
            String pais) {

        validarCadastro(apelido, email, senha,
                confirmacaoSenha);

        String emailNormalizado
                = email.trim().toLowerCase(Locale.ROOT);

        String apelidoNormalizado = apelido.trim();

        if (repository.buscarPorEmail(
                emailNormalizado) != null) {

            throw new IllegalArgumentException(
                    "E-mail já cadastrado.");
        }

        if (repository.buscarPorApelido(
                apelidoNormalizado) != null) {

            throw new IllegalArgumentException(
                    "Apelido já cadastrado.");
        }

        Usuario usuario = new Usuario(
                0,
                normalizar(nome),
                apelidoNormalizado,
                emailNormalizado,
                SenhaUtil.gerarHash(senha),
                normalizar(pais),
                Permissao.USUARIO
        );

        repository.salvar(usuario);

        return usuario;
    }

    public UsuarioAutenticado autenticar(
            String email, String senha) {

        if (!emailValido(email)
                || senha == null
                || senha.isBlank()) {

            throw new IllegalArgumentException(
                    "Informe e-mail e senha válidos.");
        }

        Usuario usuario = repository.buscarPorEmail(
                email.trim().toLowerCase(Locale.ROOT));

        if (usuario == null
                || !SenhaUtil.verificarSenha(
                        senha, usuario.getSenhaHash())) {

            throw new SecurityException(
                    "E-mail ou senha incorretos.");
        }

        return new UsuarioAutenticado(
                usuario.getIdUsuario(),
                usuario.getApelido(),
                usuario.getPermissao()
        );
    }

    public static void validarCadastro(
            String apelido,
            String email,
            String senha,
            String confirmacaoSenha) {

        if (apelido == null || apelido.isBlank()) {
            throw new IllegalArgumentException(
                    "Informe o apelido.");
        }

        if (apelido.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "O apelido deve ter até 50 caracteres.");
        }

        if (!emailValido(email)) {
            throw new IllegalArgumentException(
                    "Informe um e-mail válido.");
        }

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                    "Informe a senha.");
        }

        if (!senha.equals(confirmacaoSenha)) {
            throw new IllegalArgumentException(
                    "As senhas não coincidem.");
        }
    }

    public static boolean emailValido(String email) {

        return email != null
                && email.trim().length() <= 100
                && email.trim().matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
