package br.com.jajoguei.dto;

public record ComentarioDTO(
        int idComentario,
        int idUsuario,
        String apelido,
        String texto
        ) {

}
