package br.com.jajoguei.dto;

import br.com.jajoguei.model.Permissao;

public record UsuarioAutenticado(
        int idUsuario,
        String apelido,
        Permissao permissao
        ) {

}
