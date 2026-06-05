package cn.geekcity.xiot.support.vertx.database.proxy;

import java.util.HashMap;
import java.util.Map;

public class DatabaseProxyHolder {

    private static DatabaseProxyHolder INSTANCE;
    private static final Object OBJECT = new Object();

    public static DatabaseProxyHolder getInstance() {
        synchronized (OBJECT) {
            if (INSTANCE == null) {
                INSTANCE = new DatabaseProxyHolder();
            }

            return INSTANCE;
        }
    }

    private final Map<String, DatabaseProxy> proxies = new HashMap<>();

    private DatabaseProxyHolder() {
    }

    public void put(String name, DatabaseProxy helper) {
        proxies.put(name, helper);
    }

    public DatabaseProxy get(String name) {
        return proxies.get(name);
    }

//    public Future<Void> initialize() {
//        return FutureMerger.merge(helpers.values().stream().map(DatabaseProxy::initialize).collect(Collectors.toList()))
//                .map(x -> null);
//    }
}
