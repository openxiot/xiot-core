package cn.geekcity.xiot.support.vertx.database.proxy.impl;

import cn.geekcity.xiot.support.vertx.database.proxy.DatabaseProxy;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.jdbcclient.JDBCPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;

import java.util.*;
import java.util.stream.Collectors;

public class DatabaseProxyJdbcImpl implements DatabaseProxy {

    private final String TAG = DatabaseProxyJdbcImpl.class.getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);
    private final JDBCPool pool;
    private final boolean mysql;

    public DatabaseProxyJdbcImpl(Vertx vertx, JsonObject config) {
        logger.info("config: " + config);
        pool = JDBCPool.pool(vertx, config);
        mysql = isMysql(config.getString("jdbcUrl", ""));
    }

    private boolean isMysql(String url) {
        return url.startsWith("jdbc:mysql");
    }

    @Override
    public Future<Boolean> exists(String traceId, String table) {
        Promise<Boolean> promise = Promise.promise();

        logger.info(String.format("[%s] exists: %s ?", traceId, table));

        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = '" + table.toUpperCase() + "'";

        execSQL(traceId, sql)
                .onSuccess(x -> {
                    logger.info(String.format("[%s] tableExists: %s onSuccess: %s", traceId, table, x.toString()));

                    if (x.size() == 1) {
                        Object item0 = x.getValue(0);
                        if (item0 instanceof JsonObject) {
                            JsonObject o = (JsonObject) item0;
                            int count = o.getInteger("COUNT(*)", 0);
                            promise.complete(count == 1);
                        } else {
                            promise.fail("item[0] not JsonObject");
                        }
                    } else {
                        promise.fail("result.size != 1");
                    }
                })
                .onFailure(promise::fail);

        return promise.future();
    }

    @Override
    public Future<JsonArray> execSQL(String traceId, String sql) {
        Promise<JsonArray> promise = Promise.promise();

        logger.info(String.format("[%s:1] %s", traceId, sql));

        pool.query(sql)
                .execute()
                .map(this::toJsonArray)
                .onSuccess(x -> {
                    logger.info(String.format("[%s:2] => %s", traceId, x.toString()));
                    promise.complete(x);
                })
                .onFailure(e -> {
                    logger.info(String.format("[%s:3] => fail: %s", traceId, e.getMessage()));
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<List<Map<String, Object>>> rawQuery(String traceId, String sql, String[] selectionArgs) {
        logger.debug(sql);
        return pool.preparedQuery(sql)
                .execute(Tuple.from(selectionArgs))
                .map(this::toList);
    }

    @Override
    public Future<Map<String, Object>> rawQueryOne(String traceId, String sql, String[] selectionArgs) {
        Promise<Map<String, Object>> promise = Promise.promise();

        logger.debug(sql);

        rawQuery(traceId, sql, selectionArgs)
                .onFailure(promise::fail)
                .onSuccess(x -> {
                    if (x.size() == 1) {
                        promise.complete(x.get(0));
                    } else {
                        logger.info(String.format("[%s] => fail: result.size error: %d, sql: %s", traceId, x.size(), sql));
                    }
                });

        return promise.future();
    }

    /**
     * SELECT (DID, TYPE, ONLINE) FROM DEVICE;
     */
    @Override
    public Future<List<Map<String, Object>>> query(String traceId, String table, String[] fields) {
        String sql = "SELECT * FROM " + table.toUpperCase();
        logger.info(String.format("[%s] %s", traceId, sql));
        return pool.query(sql)
                .execute()
                .map(x -> {
                    logger.info(String.format("[%s] => %s", traceId, toJsonArray(x)));
                    return toList(x, fields);
                });
    }

    @Override
    public Future<List<Map<String, Object>>> query(String traceId, String table, String[] fields, String selection, String[] selectionArgs) {
        String sql = String.format("SELECT %s FROM %s WHERE %s", String.join(", ", fields).toUpperCase(), table.toUpperCase(), selection);
        logger.info(String.format("[%s] %s", traceId, sql));
        logger.info(String.format("[%s] %s", traceId, String.join(" ", selectionArgs)));
        return pool.preparedQuery(sql)
                .execute(Tuple.from(selectionArgs))
                .map(x -> {
                    logger.info(String.format("[%s] => %s", traceId, toJsonArray(x)));
                    return toList(x, fields);
                });
    }

    @Override
    public Future<Map<String, Object>> queryOne(String traceId, String table, String[] fields, String selection, String[] selectionArgs) {
        Promise<Map<String, Object>> promise = Promise.promise();

        query(traceId, table, fields, selection, selectionArgs)
                .onFailure(promise::fail)
                .onSuccess(x -> {
                    if (x.size() == 1) {
                        promise.complete(x.get(0));
                    } else {
                        promise.fail("result.size error: " + x.size());
                    }
                });

        return promise.future();
    }

    /**
     * INSERT INTO DEVICE (DID, TYPE, ONLINE) VALUES ('aaa', 'xxx', 1), ('bbb', 'xxx', 1);
     */
    @Override
    public Future<Void> bulkInsert(String traceId, String table, List<Map<String, Object>> list) {
        return this.bulkUpsert(traceId, table, list, null);
    }

    /**
     * INSERT INTO DEVICE (DID, TYPE, ONLINE) VALUES ('aaa', 'xxx', 1), ('bbb', 'xxx', 1)
     * ON DUPLICATE KEY UPDATE DID=VALUES(DID), TYPE=VALUES(TYPE), ONLINE=VALUES(ONLINE);
     */
    @Override
    public Future<Void> bulkUpsert(String traceId, String table, String key, List<Map<String, Object>> list) {
        return this.bulkUpsert(traceId, table, list, key);
    }

    /**
     * INSERT INTO DEVICE (DID, TYPE, ONLINE) VALUES ('aaa', 'xxx', 1);
     */
    @Override
    public Future<Void> insert(String traceId, String table, Map<String, Object> values) {
        return this.upsert(traceId, table, values, null);
    }

    /**
     * INSERT INTO device_summary (did, type, online, accesspoint, bridge, timestamp) VALUES (?, ?, ?, ?, ?, ?)
     * ON DUPLICATE KEY UPDATE type=VALUES(type), online=VALUES(online), accesspoint=VALUES(accesspoint), bridge=VALUES(bridge), timestamp=VALUES(timestamp);
     */
    @Override
    public Future<Void> upsert(String traceId, String table, String key, Map<String, Object> values) {
        return this.upsert(traceId, table, values, key);
    }

    /**
     * DELETE FROM DEVICE
     */
    @Override
    public Future<Void> delete(String traceId, String table) {
        Promise<Void> promise = Promise.promise();

        String sql = "DELETE FROM " + table.toUpperCase();
        logger.info(String.format("[%s] %s", traceId, sql));

        pool.query(sql)
                .execute()
                .onFailure(e -> {
                    logger.info(String.format("[%s] %s => fail: %s", traceId, sql, e.getMessage()));
                    promise.fail(e);
                })
                .onSuccess(rows -> {
                    logger.info(String.format("[%s] %s => success!", traceId, sql));
                    promise.complete();
                });

        return promise.future();
    }

    @Override
    public Future<Void> delete(String traceId, String table, String selection, String[] selectionArgs) {
        String sql = String.format("DELETE FROM %s WHERE %s", table.toUpperCase(), selection);

        Promise<Void> promise = Promise.promise();

        pool.preparedQuery(sql)
                .execute(Tuple.from(selectionArgs))
                .onFailure(e -> {
                    logger.info(String.format("[%s] %s => fail: %s", traceId, sql, e.getMessage()));
                    promise.fail(e);
                })
                .onSuccess(rows -> {
                    logger.info(String.format("[%s] %s => success!", traceId, sql));
                    promise.complete();
                });

        return promise.future();
    }

    @Override
    public Future<Void> update(String traceId, String table, Map<String, Object> values) {
        if (values.isEmpty()) {
            return Future.succeededFuture();
        }

        StringBuilder fields = new StringBuilder();
        int i = 0;
        for (String key : values.keySet()) {
            if (i > 0) {
                fields.append(", ");
            }
            fields.append(key.toUpperCase());
            fields.append(" = ");
            fields.append(getValue(values.get(key)));

            Object v = values.get(key);
            if (v instanceof String) {
                fields.append("'").append(v).append("'");
            } else {
                fields.append(v);
            }

            i++;
        }

        String sql = String.format("UPDATE %s SET %s", table.toUpperCase(), fields);
        logger.info(String.format("[%s] %s", traceId, sql));
        return pool.preparedQuery(sql)
                .execute()
                .map(x -> null);
    }

//    @Override
//    public Future<Void> update(String traceId, String table, Map<String, Object> values, String where, String[] selectionArgs) {
////        if (values.isEmpty()) {
////            return Future.succeededFuture();
////        }
////
////        StringBuilder fields = new StringBuilder();
////        int i = 0;
////        for (String key : values.keySet()) {
////            if (i > 0) {
////                fields.append(", ");
////            }
////            fields.append(key.toUpperCase());
////            fields.append(" = ");
////
////            Object v = values.get(key);
////            if (v instanceof String) {
////                fields.append("'").append(v).append("'");
////            } else {
////                fields.append(v);
////            }
////
////            i++;
////        }
////
////        String sql = String.format("UPDATE %s SET %s WHERE %s", table.toUpperCase(), fields, where);
////        logger.info("query: " + sql);
////        logger.info("args: " + String.join(" ", selectionArgs));
////        return pool.preparedQuery(sql)
////                .execute(Tuple.from(selectionArgs))
////                .map(x -> null);
//
//        if (values.isEmpty()) {
//            return Future.succeededFuture();
//        }
//
//        StringBuilder fields = new StringBuilder();
//        List<Object> args = new ArrayList<>(values.size() + selectionArgs.length);
//        int i = 0;
//
//        for (Map.Entry<String, Object> entry : values.entrySet()) {
//            if (i > 0) {
//                fields.append(", ");
//            }
//
//            fields.append(entry.getKey());
//            fields.append(" = ?");
//
////            args.add(getValue(entry.getValue()));
//            args.add(entry.getValue());
//
//            i++;
//        }
//
//        args.addAll(Arrays.asList(selectionArgs));
//
//        String sql = String.format("UPDATE %s SET %s WHERE %s", table.toUpperCase(), fields, where);
//        Tuple tuple = Tuple.from(args);
//
//        logger.info(String.format("[%s] %s %S", traceId, sql, toJsonObject(tuple)));
//
//        Promise<Void> promise = Promise.promise();
//
//        pool.preparedQuery(sql)
//                .execute(tuple)
//                .onFailure(e -> {
//                    logger.info(String.format("[%s] %s => fail: %s", traceId, sql, e.getMessage()));
//                    promise.fail(e);
//                })
//                .onSuccess(rows -> {
//                    logger.info(String.format("[%s] %s => success!", traceId, sql));
//                    promise.complete();
//                });
//
//        return promise.future();
//    }

    @Override
    public Future<Void> update(String traceId, String table, Map<String, Object> values, String where, String[] selectionArgs) {
        if (values.isEmpty()) {
            return Future.succeededFuture();
        }

        StringBuilder fields = new StringBuilder();
        int i = 0;

        for (Map.Entry<String, Object> entry : values.entrySet()) {
            if (i > 0) {
                fields.append(", ");
            }

            fields.append(entry.getKey());
            fields.append(" = ");
            fields.append(getValue(entry.getValue()));

            i++;
        }

        String sql = String.format("UPDATE %s SET %s WHERE %s", table.toUpperCase(), fields, where);
        Tuple tuple = Tuple.from(selectionArgs);

        logger.info(String.format("[%s] %s %s", traceId, sql, toJsonObject(tuple)));

        Promise<Void> promise = Promise.promise();

        pool.preparedQuery(sql)
                .execute(tuple)
                .onFailure(e -> {
                    logger.info(String.format("[%s] %s => fail: %s", traceId, sql, e.getMessage()));
                    promise.fail(e);
                })
                .onSuccess(rows -> {
                    logger.info(String.format("[%s] %s => success!", traceId, sql));
                    promise.complete();
                });

        return promise.future();
    }

    private JsonObject toJsonObject(Tuple tuple) {
        JsonObject object = new JsonObject();

        for (int i = 0; i < tuple.size(); i++) {
            object.put(Integer.toString(i), tuple.getJson(i));
        }

        return object;
    }

    @Override
    public Future<Integer> count(String traceId, String table) {
        String sql = "SELECT COUNT(1) cnt FROM " + table.toUpperCase();

        return execSQL(traceId, sql)
                .compose(this::toCountResult)
                .onFailure(e -> logger.error(sql + " => fail: " + e.getMessage()));
    }

    @Override
    public Future<Integer> count(String traceId, String table, String selection, String[] selectionArgs) {
        StringBuilder sqlBuilder = new StringBuilder("SELECT COUNT(1) cnt FROM ");
        sqlBuilder.append(table.toUpperCase());

        if (selection != null && !selection.trim().isEmpty()) {
            sqlBuilder.append(" WHERE ").append(selection);
        }

        String sql = sqlBuilder.toString();

        return pool.preparedQuery(sql)
                .execute(Tuple.from(selectionArgs))
                .map(this::toJsonArray)
                .compose(this::toCountResult)
                .onFailure(e -> logger.error(sql + " => fail: " + e.getMessage()));
    }

    @Override
    public Future<Void> close() {
        return pool.close();
    }

    private Object getValue(Object value) {
        if (value instanceof String) {
            return "'" + value + "'";
        } else {
            return value;
        }
    }

    private Future<Integer> toCountResult(JsonArray x) {
        logger.debug("toCountResult: " + x.toString());
        if (x.size() == 1) {
            Object item0 = x.getValue(0);
            if (item0 instanceof JsonObject) {
                JsonObject o = (JsonObject) item0;
                int count = o.getInteger("CNT", 0);
                return Future.succeededFuture(count);
            } else {
                return Future.failedFuture("item0 not JsonObject");
            }
        } else {
            return Future.failedFuture("result.size != 1");
        }
    }

    private JsonArray toJsonArray(RowSet<Row> rows) {
        List<JsonObject> list = new ArrayList<>();

        for (Row row : rows) {
            list.add(row.toJson());
        }

        return new JsonArray(list);
    }

    private List<Map<String, Object>> toList(RowSet<Row> rows, String[] fields) {
        List<Map<String, Object>> list = new ArrayList<>();

        try {
            for (Row row : rows) {
                Map<String, Object> values = new HashMap<>();

                for (String field : fields) {
                    String name = field.toUpperCase();
                    values.put(name, row.getValue(field));
                }

                list.add(values);
            }
        } catch (NoSuchElementException e) {
            logger.error(e.getMessage() + ", JsonArray: " + toJsonArray(rows));
        }

        return list;
    }

    private List<Map<String, Object>> toList(RowSet<Row> rows) {
        List<Map<String, Object>> list = new ArrayList<>();

        try {
            for (Row row : rows) {
                Map<String, Object> values = new HashMap<>();

                for (int i = 0; i < row.size(); i++) {
                    String name = row.getColumnName(i).toUpperCase();
                    Object value = row.getValue(i);
                    values.put(name, value);
                }

                list.add(values);
            }
        } catch (NoSuchElementException e) {
            logger.error(e.getMessage() + ", JsonArray: " + toJsonArray(rows));
        }

        return list;
    }

    private Future<Void> upsert(String traceId, String table, Map<String, Object> values, String key) {
        if (values.isEmpty()) {
            return Future.succeededFuture();
        }

        Promise<Void> promise = Promise.promise();

        List<String> fields = new ArrayList<>(values.size());
        List<Object> fieldValues = new ArrayList<>(values.size());

        for (Map.Entry<String, Object> entry : values.entrySet()) {
            fields.add(entry.getKey());
            fieldValues.add(entry.getValue());
        }

        List<List<Object>> valuesList = new ArrayList<>(1);
        valuesList.add(fieldValues);

        String sql = (key != null) ? this.preparedUpsertSQL(traceId, table, key, fields.toArray(new String[]{}), valuesList)
                : this.preparedInsertSQL(traceId, table, fields.toArray(new String[]{}), valuesList);

        pool.query(sql)
                .execute()
                .onFailure(e -> {
                    logger.info(String.format("[%s] %s => fail: %s", traceId, sql, e.getMessage()));
                    promise.fail(e);
                })
                .onSuccess(rows -> {
                    logger.info(String.format("[%s] %s => success!", traceId, sql));
                    promise.complete();
                });

        return promise.future();
    }

    private Future<Void> bulkUpsert(String traceId, String table, List<Map<String, Object>> list, String key) {
        Promise<Void> promise = Promise.promise();

        if (! list.isEmpty()) {
            String[] fields = list.get(0).keySet().toArray(new String[]{});
            List<List<Object>> valuesList = new ArrayList<>(list.size());

            for (Map<String, Object> valuesMap : list) {
                List<Object> valuesSet = new ArrayList<>(valuesMap.size());
                for (String field : fields) {
                    valuesSet.add(valuesMap.get(field));
                }
                valuesList.add(valuesSet);
            }

            String sql = key == null ? preparedInsertSQL(traceId, table, fields, valuesList)
                    : preparedUpsertSQL(traceId, table, key, fields, valuesList);

            logger.info(sql);

            pool.query(sql).execute()
                    .onFailure(e -> {
                        logger.info(String.format("[%s] %s => fail: %s", traceId, sql, e.getMessage()));
                        promise.fail(e);
                    })
                    .onSuccess(rows -> {
                        logger.info(String.format("[%s] %s => success!", traceId, sql));
                        promise.complete();
                    });
        } else {
            promise.complete();
        }

        return promise.future();
    }

    private String preparedUpsertSQL(String traceId, String tableName, String key, String[] fields, List<List<Object>> valuesList) {
        return mysql ? _preparedUpsertSQLOnMysql(traceId, tableName, key, fields, valuesList) : _preparedUpsertSQL(traceId, tableName, key, fields, valuesList);
    }

    /**
     * SQL:
     * MERGE INTO DEVICE_SHADOW AS t
     *     USING (
     *         VALUES
     *             (1, 0, 1, '123@1234.1.1', '123@1234', '{"value":"1.0.0"}'),
     *             (2, 0, 1, '123@1234.1.2', '123@1234', '{"value":"loach"}'),
     *             (1, 0, 5, '123@1234.5.1', '123@1234', '{"value":true}'),
     *             (2, 0, 5, '123@1234.5.2', '123@1234', '{"value":"开关4"}')
     *         ) AS s (PIID, STATUS, SIID, PID, DID, PVALUE)
     * ON t.PID = s.PID
     * WHEN MATCHED THEN
     *     UPDATE SET t.STATUS = s.STATUS, t.SIID = s.SIID, t.DID = s.DID, t.PVALUE = s.PVALUE
     * WHEN NOT MATCHED THEN
     *     INSERT (PIID, STATUS, SIID, PID, DID, PVALUE) VALUES (s.PIID, s.STATUS, s.SIID, s.PID, s.DID, s.PVALUE);
     */
    private String _preparedUpsertSQL(String traceId, String tableName, String key, String[] fields, List<List<Object>> valuesList) {
        return "MERGE INTO " + tableName + " AS t\n" +
                "  USING (\n" +
                "    VALUES\n" + String.join(",\n", toValues(valuesList)) + "\n" +
                "  ) AS s (" + String.join(", ", fields).toUpperCase() + ")\n" +
                " ON t." + key.toUpperCase() + " = s." + key.toUpperCase() + "\n"+
                " WHEN MATCHED THEN\n" +
                "   UPDATE SET " + String.join(", ", assignment(fields, key)) + "\n" +
                " WHEN NOT MATCHED THEN\n" +
                "   INSERT (" + String.join(", ", toInsertFields(fields)) + ")\n" +
                "   VALUES (" + String.join(", ", toInsertValues(fields)) + ")\n";
    }

    private String _preparedUpsertSQLOnMysql(String traceId, String tableName, String key, String[] fields, List<List<Object>> valuesList) {
        StringBuilder s = new StringBuilder();
        s.append("INSERT INTO ").append(tableName.toUpperCase());
        s.append('(').append(String.join(", ", fields).toUpperCase()).append(")");
        s.append(" VALUES ");

        int i, j;
        for (i = 0; i < valuesList.size(); i++) {
            j = 0;
            if (i > 0) {
                s.append(", ");
            }

            s.append("(");

            for (Object value : valuesList.get(i)) {
                if (j > 0) {
                    s.append(", ");
                }

                s.append(getValue(value));

                j++;
            }

            s.append(")");
        }

        s.append(" ON DUPLICATE KEY UPDATE ");

        for (int k = 0; k < fields.length; k++) {
            String field = fields[k].toUpperCase();
            if (k > 0) {
                s.append(", ");
            }

            s.append(field).append("=VALUES(").append(field).append(")");
        }

        return s.toString();
    }

    // UPDATE SET时，去掉主键
    private List<String> assignment(String[] fields, String key) {
        return Arrays.stream(fields)
                .filter(x -> ! x.equals(key))
                .map(String::toUpperCase)
                .map(x -> "t." + x + " = s." + x)
                .collect(Collectors.toList());
    }

    private List<String> toInsertFields(String[] fields) {
        return Arrays.stream(fields)
                .map(String::toUpperCase)
                .collect(Collectors.toList());
    }

    private List<String> toInsertValues(String[] fields) {
        return Arrays.stream(fields)
                .map(String::toUpperCase)
                .map(x -> "s." + x)
                .collect(Collectors.toList());
    }

    private List<String> toValues(List<List<Object>> list) {
        return list.stream().map(this::toValue).collect(Collectors.toList());
    }

    private String toValue(List<Object> values) {
        return "      (" + String.join(", ", toList(values)) + ")";
    }

    private List<String> toList(List<Object> values) {
        List<String> list = new ArrayList<>();
        for (Object value : values) {
            if (value instanceof String) {
                list.add(String.format("'%s'", value));
            } else {
                if (value == null) {
                    list.add(null);
                } else {
                    list.add(value.toString());
                }
            }
        }
        return list;
    }

    private String preparedInsertSQL(String traceId, String tableName, String[] fields, List<List<Object>> valuesList) {
        StringBuilder s = new StringBuilder();
        s.append("INSERT INTO ").append(tableName.toUpperCase());
        s.append('(').append(String.join(", ", fields).toUpperCase()).append(")");
        s.append(" VALUES ");

        int i, j;
        for (i = 0; i < valuesList.size(); i++) {
            j = 0;
            if (i > 0) {
                s.append(", ");
            }

            s.append("(");

            for (Object value : valuesList.get(i)) {
                if (j > 0) {
                    s.append(", ");
                }

                s.append(getValue(value));

                j++;
            }

            s.append(")");
        }

//        only for mysql
//        if (isUpsert) {
//            s.append(" ON DUPLICATE KEY UPDATE ");
//
//            for (int k = 0; k < fields.length; k++) {
//                String field = fields[k].toUpperCase();
//                if (k > 0) {
//                    s.append(", ");
//                }
//
//                s.append(field).append("=VALUES(").append(field).append(")");
//            }
//        }

        return s.toString();
    }
}
