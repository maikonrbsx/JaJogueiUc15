package br.com.jajoguei.model;

import java.util.function.Function;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    private static SessionFactory criarSessionFactory() {

        String usuario = System.getenv("DB_USER");
        String senha = System.getenv("DB_PASSWORD");

        if (usuario == null || usuario.isBlank()
                || senha == null) {

            throw new IllegalStateException(
                    "Configure DB_USER e DB_PASSWORD.");
        }

        return new Configuration()
                .configure("hibernate.cfg.xml")
                .setProperty(
                        "hibernate.connection.username",
                        usuario)
                .setProperty(
                        "hibernate.connection.password",
                        senha)
                .buildSessionFactory();
    }

    public static synchronized SessionFactory
            getSessionFactory() {

        if (sessionFactory == null
                || sessionFactory.isClosed()) {

            sessionFactory = criarSessionFactory();
        }

        return sessionFactory;
    }

    public static <T> T executar(
            Function<Session, T> operacao) {

        try (Session session
                = getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {

                T resultado = operacao.apply(session);

                tx.commit();

                return resultado;

            } catch (RuntimeException e) {

                if (tx.isActive()) {

                    try {

                        tx.rollback();

                    } catch (RuntimeException falhaRollback) {

                        e.addSuppressed(falhaRollback);
                    }
                }

                throw e;
            }
        }
    }

    public static synchronized void shutdown() {

        if (sessionFactory != null
                && !sessionFactory.isClosed()) {

            sessionFactory.close();
        }

        sessionFactory = null;
    }
}
