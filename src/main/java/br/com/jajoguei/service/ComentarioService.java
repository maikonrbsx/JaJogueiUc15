package br.com.jajoguei.service;

import br.com.jajoguei.dto.ComentarioDTO;
import br.com.jajoguei.dto.UsuarioAutenticado;
import br.com.jajoguei.model.Comentario;
import br.com.jajoguei.model.Jogo;
import br.com.jajoguei.model.Usuario;
import br.com.jajoguei.repository.ComentarioRepository;
import br.com.jajoguei.repository.JogoRepository;
import br.com.jajoguei.repository.UsuarioRepository;
import java.util.List;
import java.util.Objects;

public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final JogoRepository jogoRepository;

    public ComentarioService(
            ComentarioRepository comentarioRepository,
            UsuarioRepository usuarioRepository,
            JogoRepository jogoRepository) {

        this.comentarioRepository
                = Objects.requireNonNull(comentarioRepository);

        this.usuarioRepository
                = Objects.requireNonNull(usuarioRepository);

        this.jogoRepository
                = Objects.requireNonNull(jogoRepository);
    }

    public ComentarioDTO publicar(
            UsuarioAutenticado usuarioAutenticado,
            int idJogo,
            String texto) {

        if (usuarioAutenticado == null
                || usuarioAutenticado.idUsuario() <= 0) {

            throw new SecurityException(
                    "É necessário estar autenticado.");
        }

        validarTexto(texto);

        Usuario usuario = usuarioRepository.buscarPorId(
                usuarioAutenticado.idUsuario());

        if (usuario == null) {
            throw new SecurityException(
                    "Usuário não encontrado.");
        }

        Jogo jogo = jogoRepository.buscarPorId(idJogo);

        if (jogo == null) {
            throw new IllegalArgumentException(
                    "Jogo não encontrado.");
        }

        Comentario comentario = new Comentario(
                0,
                texto.trim(),
                usuario,
                jogo
        );

        comentarioRepository.salvar(comentario);

        return converter(comentario);
    }

    public List<ComentarioDTO> listarPorJogo(int idJogo) {

        if (idJogo <= 0) {
            throw new IllegalArgumentException(
                    "Identificador de jogo inválido.");
        }

        return comentarioRepository
                .listarPorJogo(idJogo)
                .stream()
                .map(this::converter)
                .toList();
    }

    public static void validarTexto(String texto) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(
                    "O comentário não pode estar vazio.");
        }
    }

    private ComentarioDTO converter(
            Comentario comentario) {

        return new ComentarioDTO(
                comentario.getIdComentario(),
                comentario.getUsuario().getIdUsuario(),
                comentario.getUsuario().getApelido(),
                comentario.getTextoComentario()
        );
    }
}
