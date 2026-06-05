package cn.geekcity.xiot.support.vertx.database.proxy;

import cn.geekcity.xiot.support.vertx.database.proxy.impl.DatabaseProxyJdbcImpl;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;

public interface DatabaseProxy {

    static DatabaseProxy create(Vertx vertx, JsonObject config) {
        return new DatabaseProxyJdbcImpl(vertx, config);
    }

    Future<Boolean> exists(String traceId, String table);

    Future<JsonArray> execSQL(String traceId, String sql);

    Future<List<Map<String, Object>>> rawQuery(String traceId, String sql, String[] selectionArgs);

    Future<Map<String, Object>> rawQueryOne(String traceId, String sql, String[] selectionArgs);

    Future<List<Map<String, Object>>> query(String traceId, String table, String[] fields);

    Future<List<Map<String, Object>>> query(String traceId, String table, String[] fields, String selection, String[] selectionArgs);

    Future<Map<String, Object>> queryOne(String traceId, String table, String[] fields, String selection, String[] selectionArgs);

    Future<Void> bulkInsert(String traceId, String table, List<Map<String, Object>> list);

    Future<Void> bulkUpsert(String traceId, String table, String key, List<Map<String, Object>> list);

    Future<Void> insert(String traceId, String table, Map<String, Object> values);

    Future<Void> upsert(String traceId, String table, String key, Map<String, Object> values);

    Future<Void> delete(String traceId, String table);

    Future<Void> delete(String traceId, String table, String selection, String[] selectionArgs);

    Future<Void> update(String traceId, String table, Map<String, Object> values);

    Future<Void> update(String traceId, String table, Map<String, Object> values, String where, String[] selectionArgs);

    Future<Integer> count(String traceId, String table);

    Future<Integer> count(String traceId, String table, String selection, String[] selectionArgs);

    Future<Void> close();
}
