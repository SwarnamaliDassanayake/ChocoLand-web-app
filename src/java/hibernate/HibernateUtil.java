package hibernate;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
public class HibernateUtil {
     private static final SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed." + ex);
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


//
//package hibernate;
//
//import org.hibernate.SessionFactory;
//import org.hibernate.cfg.Configuration;
//import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
//import org.hibernate.boot.registry.StandardServiceRegistry;
//
//public class HibernateUtil {
//
//    private static final SessionFactory sessionFactory;
//
//    static {
//        try {
//            // Create configuration instance & configure from hibernate.cfg.xml
//            Configuration configure = new Configuration();
//            configure.configure("hibernate.cfg.xml");
//
//            // Create ServiceRegistry from configuration properties
//            StandardServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
//                    .applySettings(configure.getProperties()).build();
//
//            // Build SessionFactory using the ServiceRegistry
//            sessionFactory = configure.buildSessionFactory(serviceRegistry);
//
//        } catch (Throwable ex) {
//            System.err.println("Initial SessionFactory creation failed: " + ex);
//            throw new ExceptionInInitializerError(ex);
//        }
//    }
//
////    private static final 
//    public static SessionFactory getSessionFactory() {
//        return sessionFactory;
//    }
//
//    public static void shutdown() {
//        getSessionFactory().close();
//    }
//}





