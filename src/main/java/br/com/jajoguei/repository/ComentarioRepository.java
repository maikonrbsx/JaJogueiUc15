package br.com.jajoguei.repository;

import br.com.jajoguei.model.Comentario;
import br.com.jajoguei.model.HibernateUtil;
import java.util.List;

public class ComentarioRepository {

    public void salvar(Comentario comentario) {

        HibernateUtil.executar(session -> {

            session.persist(comentario);

            return null;
        });
    }

    public List<Comentario> listarPorJogo(int idJogo) {

        return HibernateUtil.executar(session
                -> session.createQuery(
                        "SELECT c FROM Comentario c "
                        + "JOIN FETCH c.usuario "
                        + "JOIN FETCH c.jogo "
                        + "WHERE c.jogo.idJogo = :id "
                        + "ORDER BY c.idComentario",
                        Comentario.class)
                        .setParameter("id", idJogo)
                        .getResultList());
    }

    public boolean existe(
            int idUsuario,
            int idJogo,
            String texto) {

        return HibernateUtil.executar(session
                -> session.createQuery(
                        "SELECT COUNT(c) FROM Comentario c "
                        + "WHERE c.usuario.idUsuario = :usuario "
                        + "AND c.jogo.idJogo = :jogo "
                        + "AND c.textoComentario = :texto",
                        Long.class)
                        .setParameter("usuario", idUsuario)
                        .setParameter("jogo", idJogo)
                        .setParameter("texto", texto)
                        .getSingleResult() > 0);
    }
}
