package br.com.jajoguei.atividade1jajoguei;

import br.com.jajoguei.dto.DadosJogo;
import br.com.jajoguei.dto.UsuarioAutenticado;
import br.com.jajoguei.model.Permissao;
import br.com.jajoguei.service.ComentarioService;
import br.com.jajoguei.service.JogoService;
import br.com.jajoguei.service.SenhaUtil;
import br.com.jajoguei.service.UsuarioService;

public class Atividade1JaJoguei {

    private static int aprovados;
    private static int reprovados;

    public static void main(String[] args) {

        aprovados = 0;
        reprovados = 0;

        System.out.println(
                "========================================");
        System.out.println(
                "JA JOGUEI - UC15 - ETAPA 6");
        System.out.println(
                "TESTES DAS REGRAS DE NEGOCIO");
        System.out.println(
                "========================================");

        testar("E-mail valido", () -> {

            verificar(UsuarioService.emailValido(
                    "teste@example.com"));
        });

        testar("E-mail invalido", () -> {

            verificar(!UsuarioService.emailValido(
                    "email-invalido"));
        });

        testar("Cadastro valido", () -> {

            UsuarioService.validarCadastro(
                    "JogadorTeste",
                    "teste@example.com",
                    "SenhaTeste123",
                    "SenhaTeste123");
        });

        testar("Senhas diferentes", () -> {

            esperarExcecao(
                    IllegalArgumentException.class,
                    () -> UsuarioService.validarCadastro(
                            "JogadorTeste",
                            "teste@example.com",
                            "Senha123",
                            "Senha456"));
        });

        testar("Apelido vazio", () -> {

            esperarExcecao(
                    IllegalArgumentException.class,
                    () -> UsuarioService.validarCadastro(
                            "",
                            "teste@example.com",
                            "Senha123",
                            "Senha123"));
        });

        testar("Protecao e verificacao de senha", () -> {

            String senha = "SenhaTeste123";

            String hash = SenhaUtil.gerarHash(senha);

            verificar(!senha.equals(hash));

            verificar(SenhaUtil.verificarSenha(
                    senha, hash));

            verificar(!SenhaUtil.verificarSenha(
                    "SenhaIncorreta", hash));

            verificar(!hash.equals(
                    SenhaUtil.gerarHash(senha)));
        });

        testar("Dados de jogo validos", () -> {

            JogoService.validarDados(
                    new DadosJogo(
                            "Jogo Teste",
                            "Aventura",
                            "Descricao de teste",
                            "Estudio Teste",
                            "PC"));
        });

        testar("Dados de jogo incompletos", () -> {

            esperarExcecao(
                    IllegalArgumentException.class,
                    () -> JogoService.validarDados(
                            new DadosJogo(
                                    "",
                                    "Aventura",
                                    "Descricao",
                                    "Estudio",
                                    "PC")));
        });

        testar("Administrador autorizado", () -> {

            JogoService.exigirAdministrador(
                    new UsuarioAutenticado(
                            1,
                            "AdminTeste",
                            Permissao.ADMIN));
        });

        testar("Usuario comum sem autorizacao", () -> {

            esperarExcecao(
                    SecurityException.class,
                    () -> JogoService.exigirAdministrador(
                            new UsuarioAutenticado(
                                    2,
                                    "JogadorTeste",
                                    Permissao.USUARIO)));
        });

        testar("Comentario valido", () -> {

            ComentarioService.validarTexto(
                    "Excelente jogo!");
        });

        testar("Comentario vazio", () -> {

            esperarExcecao(
                    IllegalArgumentException.class,
                    () -> ComentarioService.validarTexto(
                            "   "));
        });

        System.out.println(
                "========================================");

        System.out.println(
                "Total: " + (aprovados + reprovados));

        System.out.println(
                "Aprovados: " + aprovados);

        System.out.println(
                "Reprovados: " + reprovados);

        System.out.println(
                "========================================");

        if (reprovados > 0) {

            throw new IllegalStateException(
                    "Existem testes reprovados.");
        }

        System.out.println(
                "TODOS OS TESTES FORAM APROVADOS.");
    }

    private static void testar(
            String nome, Runnable teste) {

        try {

            teste.run();

            aprovados++;

            System.out.println(
                    "[APROVADO] " + nome);

        } catch (RuntimeException | AssertionError e) {

            reprovados++;

            System.out.println(
                    "[REPROVADO] " + nome
                    + " - " + e.getMessage());
        }
    }

    private static void verificar(boolean condicao) {

        if (!condicao) {

            throw new AssertionError(
                    "Resultado diferente do esperado.");
        }
    }

    private static void esperarExcecao(
            Class<? extends RuntimeException> tipo,
            Runnable operacao) {

        try {

            operacao.run();

        } catch (RuntimeException e) {

            if (tipo.isInstance(e)) {
                return;
            }

            throw new AssertionError(
                    "Excecao inesperada: "
                    + e.getClass().getSimpleName(), e);
        }

        throw new AssertionError(
                "A excecao esperada nao ocorreu.");
    }
}
