package br.com.jajoguei.service;

import br.com.jajoguei.dto.DadosJogo;
import br.com.jajoguei.dto.UsuarioAutenticado;
import br.com.jajoguei.model.Jogo;
import br.com.jajoguei.model.Permissao;
import br.com.jajoguei.repository.JogoRepository;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class JogoService {

    private final JogoRepository repository;

    public JogoService(JogoRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public Jogo cadastrar(
            UsuarioAutenticado usuario,
            DadosJogo dados) {

        exigirAdministrador(usuario);
        validarDados(dados);

        if (repository.buscarPorNome(
                dados.nome().trim()) != null) {

            throw new IllegalArgumentException(
                    "Já existe um jogo com esse nome.");
        }

        Jogo jogo = new Jogo(
                0,
                dados.nome().trim(),
                dados.genero().trim(),
                dados.descricao().trim(),
                dados.estudio().trim(),
                dados.plataformas().trim()
        );

        repository.salvar(jogo);

        return jogo;
    }

    public Jogo editar(
            UsuarioAutenticado usuario,
            int idJogo,
            DadosJogo dados) {

        exigirAdministrador(usuario);
        validarDados(dados);

        Jogo jogo = buscarPorId(idJogo);

        Jogo existente = repository.buscarPorNome(
                dados.nome().trim());

        if (existente != null
                && existente.getIdJogo() != idJogo) {

            throw new IllegalArgumentException(
                    "Já existe outro jogo com esse nome.");
        }

        jogo.setNomeDoJogo(dados.nome().trim());
        jogo.setGenero(dados.genero().trim());
        jogo.setDescricao(dados.descricao().trim());
        jogo.setEstudio(dados.estudio().trim());
        jogo.setPlataformas(dados.plataformas().trim());

        repository.atualizar(jogo);

        return jogo;
    }

    public void excluir(
            UsuarioAutenticado usuario,
            int idJogo) {

        exigirAdministrador(usuario);

        repository.excluirComComentarios(idJogo);
    }

    public Jogo buscarPorId(int idJogo) {

        if (idJogo <= 0) {
            throw new IllegalArgumentException(
                    "Identificador de jogo inválido.");
        }

        Jogo jogo = repository.buscarPorId(idJogo);

        if (jogo == null) {
            throw new IllegalArgumentException(
                    "Jogo não encontrado.");
        }

        return jogo;
    }

    public List<Jogo> listar() {
        return repository.listar();
    }

    public List<Jogo> pesquisar(String termo) {

        String filtro = termo == null
                ? ""
                : termo.trim().toLowerCase(Locale.ROOT);

        return repository.listar()
                .stream()
                .filter(jogo
                        -> jogo.getNomeDoJogo()
                        .toLowerCase(Locale.ROOT)
                        .contains(filtro)
                || jogo.getGenero()
                        .toLowerCase(Locale.ROOT)
                        .contains(filtro))
                .toList();
    }

    public static void validarDados(DadosJogo dados) {

        if (dados == null) {
            throw new IllegalArgumentException(
                    "Informe os dados do jogo.");
        }

        validarCampo(dados.nome(), "Nome", 100);
        validarCampo(dados.genero(), "Gênero", 100);
        validarCampo(dados.estudio(), "Estúdio", 100);
        validarCampo(dados.plataformas(), "Plataformas", 150);

        if (dados.descricao() == null
                || dados.descricao().isBlank()) {

            throw new IllegalArgumentException(
                    "Informe a descrição.");
        }
    }

    private static void validarCampo(
            String valor, String campo, int limite) {

        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    "Informe o campo: " + campo);
        }

        if (valor.trim().length() > limite) {
            throw new IllegalArgumentException(
                    campo + " deve ter até "
                    + limite + " caracteres.");
        }
    }

    public static void exigirAdministrador(
            UsuarioAutenticado usuario) {

        if (usuario == null
                || usuario.idUsuario() <= 0
                || usuario.permissao() != Permissao.ADMIN) {

            throw new SecurityException(
                    "Operação exclusiva de administradores.");
        }
    }
}
