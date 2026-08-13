package util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory sessionFactory;

    static {
        try {
            Configuration configure = new Configuration();
            configure.configure("hibernate.cfg.xml");
            
            // Read credentials from environment variables (fallback to hibernate.cfg.xml)
            String dbUser = System.getenv("DB_USERNAME");
            String dbPass = System.getenv("DB_PASSWORD");
            
            if (dbUser != null && !dbUser.trim().isEmpty()) {
                configure.setProperty("hibernate.connection.username", dbUser);
            }
            if (dbPass != null && !dbPass.trim().isEmpty()) {
                configure.setProperty("hibernate.connection.password", dbPass);
            }

            sessionFactory = configure.buildSessionFactory();
        } catch (Throwable ex) {
            java.util.logging.Logger.getLogger(HibernateUtil.class.getName()).log(java.util.logging.Level.SEVERE, "Initial SessionFactory creation failed.", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }
}
