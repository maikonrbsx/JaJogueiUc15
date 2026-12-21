package br.com.jajoguei.service;

import br.com.jajoguei.model.Comentario;
import br.com.jajoguei.model.Jogo;
import br.com.jajoguei.model.Permissao;
import br.com.jajoguei.model.Usuario;
import br.com.jajoguei.repository.ComentarioRepository;
import br.com.jajoguei.repository.JogoRepository;
import br.com.jajoguei.repository.UsuarioRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Consumer;

public class ImportadorDados {

    private final UsuarioRepository usuarios
            = new UsuarioRepository();

    private final JogoRepository jogos
            = new JogoRepository();

    private final ComentarioRepository comentarios
            = new ComentarioRepository();

    public void importar() {

        lerArquivo("usuarios.txt", 4,
                this::importarUsuario);

        lerArquivo("jogos.txt", 5,
                this::importarJogo);

        lerArquivo("comentarios.txt", 3,
                this::importarComentario);

        System.out.println(
                "Carga inicial concluída.");
    }

    private void importarUsuario(String[] dados) {

        String email = dados[0].trim()
                .toLowerCase(Locale.ROOT);

        String senha = dados[1].trim();
        String apelido = dados[2].trim();

        Permissao permissao = converterPermissao(
                dados[3]);

        if (usuarios.buscarPorEmail(email) != null) {
            return;
        }

        UsuarioService.validarCadastro(
                apelido, email, senha, senha);

        if (usuarios.buscarPorApelido(apelido) != null) {

            throw new IllegalArgumentException(
                    "Apelido duplicado na importação.");
        }

        Usuario usuario = new Usuario(
                0,
                "Membro JaJoguei",
                apelido,
                email,
                SenhaUtil.gerarHash(senha),
                "Brasil",
                permissao
        );

        usuarios.salvar(usuario);
    }

    private void importarJogo(String[] dados) {

        String nome = dados[0].trim();

        if (jogos.buscarPorNome(nome) != null) {
            return;
        }

        Jogo jogo = new Jogo(
                0,
                nome,
                dados[1].trim(),
                dados[2].trim(),
                dados[3].trim(),
                dados[4].trim()
        );

        jogos.salvar(jogo);
    }

    private void importarComentario(String[] dados) {

        Jogo jogo = jogos.buscarPorNome(
                dados[0].trim());

        Usuario usuario = usuarios.buscarPorApelido(
                dados[1].trim());

        String texto = dados[2].trim();

        ComentarioService.validarTexto(texto);

        if (jogo == null || usuario == null) {

            throw new IllegalArgumentException(
                    "Jogo ou usuário não encontrado "
                    + "na importação de comentário.");
        }

        if (comentarios.existe(
                usuario.getIdUsuario(),
                jogo.getIdJogo(),
                texto)) {

            return;
        }

        Comentario comentario = new Comentario(
                0,
                texto,
                usuario,
                jogo
        );

        comentarios.salvar(comentario);
    }

    private Permissao converterPermissao(String valor) {

        return switch (valor.trim().toUpperCase(Locale.ROOT)) {

            case "ADMIN" ->
                Permissao.ADMIN;

            case "COMUM", "USUARIO" ->
                Permissao.USUARIO;

            default ->
                throw new IllegalArgumentException(
                        "Permissão desconhecida na importação.");
        };
    }

    private void lerArquivo(
            String nomeArquivo,
            int quantidadeCampos,
            Consumer<String[]> operacao) {

        Path caminho = Path.of(nomeArquivo);

        int numeroLinha = 0;

        try (var leitor = Files.newBufferedReader(
                caminho, StandardCharsets.UTF_8)) {

            String linha;

            while ((linha = leitor.readLine()) != null) {

                numeroLinha++;

                if (linha.isBlank()) {
                    continue;
                }

                String[] dados = linha.split(
                        ";", quantidadeCampos);

                if (dados.length != quantidadeCampos) {

                    throw new IllegalArgumentException(
                            "Quantidade de campos inválida.");
                }

                operacao.accept(dados);
            }

        } catch (IOException | RuntimeException e) {

            throw new IllegalStateException(
                    "Falha na importação de "
                    + nomeArquivo
                    + ", linha " + numeroLinha, e);
        }
    }
}
