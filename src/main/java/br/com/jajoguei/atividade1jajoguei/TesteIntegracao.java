package br.com.jajoguei.atividade1jajoguei;

import br.com.jajoguei.dto.DadosJogo;
import br.com.jajoguei.dto.UsuarioAutenticado;
import br.com.jajoguei.model.HibernateUtil;
import br.com.jajoguei.model.Jogo;
import br.com.jajoguei.model.Permissao;
import br.com.jajoguei.model.Usuario;
import br.com.jajoguei.repository.ComentarioRepository;
import br.com.jajoguei.repository.JogoRepository;
import br.com.jajoguei.repository.UsuarioRepository;
import br.com.jajoguei.service.ComentarioService;
import br.com.jajoguei.service.ImportadorDados;
import br.com.jajoguei.service.JogoService;
import br.com.jajoguei.service.UsuarioService;

public class TesteIntegracao {

    public static void main(String[] args) {

        UsuarioRepository usuarios
                = new UsuarioRepository();

        JogoRepository jogos
                = new JogoRepository();

        ComentarioRepository comentarios
                = new ComentarioRepository();

        UsuarioService usuarioService
                = new UsuarioService(usuarios);

        JogoService jogoService
                = new JogoService(jogos);

        ComentarioService comentarioService
                = new ComentarioService(
                        comentarios, usuarios, jogos);

        String sufixo = Long.toString(
                System.currentTimeMillis());

        String email
                = "teste" + sufixo + "@example.com";

        String senha = "SenhaTeste123";

        Usuario usuarioTeste = null;
        Jogo jogoTeste = null;

        System.out.println(
                "========================================");
        System.out.println(
                "JA JOGUEI - TESTES DE INTEGRACAO");
        System.out.println(
                "========================================");

        try {

            HibernateUtil.executar(session -> {
                verificar(
                        "jajoguei_uc15".equals(
                                session.createNativeQuery(
                                        "SELECT DATABASE()",
                                        String.class)
                                        .getSingleResult()),
                        "Banco independente conectado");
                return null;
            });

            ImportadorDados importador
                    = new ImportadorDados();

            importador.importar();

            long[] antes = contarRegistros();

            verificar(antes[0] > 0
                    && antes[1] > 0
                    && antes[2] > 0,
                    "Importacao dos dados originais");

            importador.importar();

            verificar(java.util.Arrays.equals(
                    antes, contarRegistros()),
                    "Importacao sem duplicacoes");

            usuarioTeste = usuarioService.cadastrar(
                    "Usuario de Teste",
                    "Teste" + sufixo,
                    email,
                    senha,
                    senha,
                    "Brasil");

            verificar(usuarioTeste.getIdUsuario() > 0,
                    "Cadastro de usuario");

            UsuarioAutenticado autenticado
                    = usuarioService.autenticar(
                            email, senha);

            verificar(
                    autenticado.idUsuario()
                    == usuarioTeste.getIdUsuario()
                    && autenticado.permissao()
                    == Permissao.USUARIO,
                    "Autenticacao e permissao");

            verificar(!senha.equals(
                    usuarios.buscarPorEmail(email)
                            .getSenhaHash()),
                    "Senha protegida no banco");

            esperarExcecao(
                    IllegalArgumentException.class,
                    () -> usuarioService.cadastrar(
                            "Duplicado",
                            "Outro" + sufixo,
                            email,
                            senha,
                            senha,
                            "Brasil"),
                    "Bloqueio de e-mail duplicado");

            esperarExcecao(
                    SecurityException.class,
                    () -> usuarioService.autenticar(
                            email, "SenhaErrada"),
                    "Bloqueio de senha incorreta");

            Usuario administrador
                    = HibernateUtil.executar(session
                            -> session.createQuery(
                            "FROM Usuario u "
                            + "WHERE u.permissao = :p",
                            Usuario.class)
                            .setParameter(
                                    "p", Permissao.ADMIN)
                            .setMaxResults(1)
                            .uniqueResult());

            if (administrador == null) {
                throw new IllegalStateException(
                        "Administrador nao encontrado.");
            }

            UsuarioAutenticado admin
                    = new UsuarioAutenticado(
                            administrador.getIdUsuario(),
                            administrador.getApelido(),
                            administrador.getPermissao());

            DadosJogo dados = new DadosJogo(
                    "JogoTeste" + sufixo,
                    "Aventura",
                    "Descricao de teste",
                    "Estudio Teste",
                    "PC");

            esperarExcecao(
                    SecurityException.class,
                    () -> jogoService.cadastrar(
                            autenticado, dados),
                    "Bloqueio de cadastro sem permissao");

            jogoTeste = jogoService.cadastrar(
                    admin, dados);

            int idJogo = jogoTeste.getIdJogo();

            verificar(idJogo > 0,
                    "Cadastro de jogo");

            verificar(jogoService.pesquisar(
                    dados.nome().toUpperCase(
                            java.util.Locale.ROOT))
                    .stream()
                    .anyMatch(j -> j.getIdJogo() == idJogo),
                    "Pesquisa por nome");

            verificar(jogoService.pesquisar("aventura")
                    .stream()
                    .anyMatch(j -> j.getIdJogo() == idJogo),
                    "Pesquisa por genero");

            jogoService.editar(
                    admin,
                    idJogo,
                    new DadosJogo(
                            dados.nome(),
                            "Aventura",
                            "Descricao atualizada",
                            "Estudio Teste",
                            "PC"));

            verificar("Descricao atualizada".equals(
                    jogoService.buscarPorId(idJogo)
                            .getDescricao()),
                    "Edicao persistida");

            var comentario
                    = comentarioService.publicar(
                            autenticado,
                            idJogo,
                            "Comentario de integracao");

            verificar(comentario.idComentario() > 0,
                    "Publicacao de comentario");

            verificar(comentarioService
                    .listarPorJogo(idJogo)
                    .stream()
                    .anyMatch(c
                            -> c.idComentario()
                    == comentario.idComentario()),
                    "Consulta de comentarios");

            jogoService.excluir(admin, idJogo);

            verificar(jogos.buscarPorId(idJogo) == null
                    && comentarios.listarPorJogo(
                            idJogo).isEmpty(),
                    "Exclusao de jogo e comentarios");

            System.out.println(
                    "========================================");
            System.out.println(
                    "TODOS OS TESTES DE INTEGRACAO APROVADOS.");
            System.out.println(
                    "========================================");

        } finally {

            try {

                if (jogoTeste != null
                        && jogos.buscarPorId(
                                jogoTeste.getIdJogo()) != null) {

                    jogos.excluirComComentarios(
                            jogoTeste.getIdJogo());
                }

                if (usuarioTeste != null) {

                    int id = usuarioTeste.getIdUsuario();

                    HibernateUtil.executar(session -> {

                        Usuario usuario = session.find(
                                Usuario.class, id);

                        if (usuario != null) {
                            session.remove(usuario);
                        }

                        return null;
                    });
                }

            } finally {
                HibernateUtil.shutdown();
            }
        }
    }

    private static long[] contarRegistros() {

        return HibernateUtil.executar(session
                -> new long[]{
                    session.createQuery(
                            "SELECT COUNT(u) FROM Usuario u",
                            Long.class).getSingleResult(),
                    session.createQuery(
                            "SELECT COUNT(j) FROM Jogo j",
                            Long.class).getSingleResult(),
                    session.createQuery(
                            "SELECT COUNT(c) FROM Comentario c",
                            Long.class).getSingleResult()
                });
    }

    private static void verificar(
            boolean condicao, String nome) {

        if (!condicao) {
            throw new AssertionError(
                    "[REPROVADO] " + nome);
        }

        System.out.println("[APROVADO] " + nome);
    }

    private static void esperarExcecao(
            Class<? extends RuntimeException> tipo,
            Runnable operacao,
            String nome) {

        try {
            operacao.run();
        } catch (RuntimeException e) {

            if (tipo.isInstance(e)) {
                verificar(true, nome);
                return;
            }

            throw e;
        }

        throw new AssertionError(
                "[REPROVADO] " + nome);
    }
}
