package cn.geekcity.xiot.support.vertx.database.h2;

public class H2embedded {

    public static final String DRIVER = "org.h2.Driver";
    public static final String PROTOCOL = "jdbc:h2";

    public static String DEFAULT_DB_FILE = "./db/iot";

    private static final Object classLock = H2embedded.class;
    private static boolean initialized;

    public static void initialize() {
        synchronized (classLock) {
            if (! initialized) {
                try {
                    Class.forName(DRIVER).newInstance();
                } catch (InstantiationException | IllegalAccessException | ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }

                initialized = true;
            }
        }
    }
}
