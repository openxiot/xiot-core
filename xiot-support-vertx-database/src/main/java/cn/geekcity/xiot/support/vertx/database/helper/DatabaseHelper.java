package cn.geekcity.xiot.support.vertx.database.helper;

import cn.geekcity.xiot.support.vertx.database.proxy.DatabaseProxy;
import cn.geekcity.xiot.utils.future.FutureMerger;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class DatabaseHelper {

    private static final String TAG = DatabaseHelper.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);

    private DatabaseHelper() {
    }

    public static Future<Void> createTables(Vertx vertx, JsonObject dbConfig, Map<String, String> tables) {
        List<Future<Void>> futures = new ArrayList<>();

        logger.info("createTables: " + String.join(",", tables.keySet()));

        DatabaseProxy database = DatabaseProxy.create(vertx, dbConfig);

        for (Map.Entry<String, String> item : tables.entrySet()) {
            String table = item.getKey();
            String sql = item.getValue();

            Future<Void> future = database.exists("createTables", table)
                    .compose(exists -> {
                        try {
                            if (exists) {
                                return Future.succeededFuture();
                            } else {
                                return database.execSQL("createTables", sql).map(x -> null);
                            }
                        } catch (Exception e) {
                            logger.error(String.format("createTables [%s] failed: %s", table, e.getMessage()));
                            return Future.failedFuture(e);
                        }
                    });

            futures.add(future);
        }

        return FutureMerger.merge(futures).compose(x -> database.close());
    }

    public static Future<Void> deleteTables(Vertx vertx, JsonObject dbConfig, Collection<String> tables) {
        List<Future<Void>> futures = new ArrayList<>();

        logger.info("deleteTables: " + String.join(",", tables));

        DatabaseProxy database = DatabaseProxy.create(vertx, dbConfig);

        for (String table : tables) {
            Future<Void> future = database.exists("deleteTables", table)
                    .compose(exists -> {
                        try {
                            if (exists) {
                                return database.delete("deleteTables", table);
                            } else {
                                return Future.succeededFuture();
                            }
                        } catch (Exception e) {
                            logger.error(String.format("deleteTables [%s] failed: %s", table, e.getMessage()));
                            return Future.failedFuture(e);
                        }
                    });

            futures.add(future);
        }

        return FutureMerger.merge(futures).compose(x -> database.close());
    }
}
