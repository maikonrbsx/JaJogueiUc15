package br.com.jajoguei.repository;

import br.com.jajoguei.model.HibernateUtil;
import br.com.jajoguei.model.Usuario;

public class UsuarioRepository {

    public void salvar(Usuario usuario) {

        HibernateUtil.executar(session -> {

            session.persist(usuario);

            return null;
        });
    }

    public Usuario buscarPorId(int idUsuario) {

        return HibernateUtil.executar(session
                -> session.find(Usuario.class, idUsuario));
    }

    public Usuario buscarPorEmail(String email) {

        return HibernateUtil.executar(session
                -> session.createQuery(
                        "FROM Usuario u "
                        + "WHERE u.email = :email",
                        Usuario.class)
                        .setParameter("email", email)
                        .uniqueResult());
    }

    public Usuario buscarPorApelido(String apelido) {

        return HibernateUtil.executar(session
                -> session.createQuery(
                        "FROM Usuario u "
                        + "WHERE u.apelido = :apelido",
                        Usuario.class)
                        .setParameter("apelido", apelido)
                        .uniqueResult());
    }
}
