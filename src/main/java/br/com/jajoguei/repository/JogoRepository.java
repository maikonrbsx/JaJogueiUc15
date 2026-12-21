package br.com.jajoguei.repository;

import br.com.jajoguei.model.HibernateUtil;
import br.com.jajoguei.model.Jogo;
import java.util.List;

public class JogoRepository {

    public void salvar(Jogo jogo) {

        HibernateUtil.executar(session -> {

            session.persist(jogo);

            return null;
        });
    }

    public void atualizar(Jogo jogo) {

        HibernateUtil.executar(session -> {

            session.merge(jogo);

            return null;
        });
    }

    public Jogo buscarPorId(int idJogo) {

        return HibernateUtil.executar(session
                -> session.find(Jogo.class, idJogo));
    }

    public Jogo buscarPorNome(String nome) {

        return HibernateUtil.executar(session
                -> session.createQuery(
                        "FROM Jogo j "
                        + "WHERE j.nomeDoJogo = :nome",
                        Jogo.class)
                        .setParameter("nome", nome)
                        .uniqueResult());
    }

    public List<Jogo> listar() {

        return HibernateUtil.executar(session
                -> session.createQuery(
                        "FROM Jogo j ORDER BY j.nomeDoJogo",
                        Jogo.class)
                        .getResultList());
    }

    public void excluirComComentarios(int idJogo) {

        HibernateUtil.executar(session -> {

            Jogo jogo = session.find(
                    Jogo.class, idJogo);

            if (jogo == null) {

                throw new IllegalArgumentException(
                        "Jogo não encontrado.");
            }

            session.createMutationQuery(
                    "DELETE FROM Comentario c "
                    + "WHERE c.jogo.idJogo = :id")
                    .setParameter("id", idJogo)
                    .executeUpdate();

            session.remove(jogo);

            return null;
        });
    }
}
