package cn.geekcity.xiot.support.vertx.database.proxy;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.time.LocalDateTime;
import java.util.Map;

public final class DatabaseValues {

    private DatabaseValues() {
    }

    public static LocalDateTime getLocalDateTime(Map<String, Object> values, String key, LocalDateTime defaultValue) {
        Object value = values.get(key.toUpperCase());
        if (value instanceof LocalDateTime) {
            return (LocalDateTime) value;
        }

        return defaultValue;
    }

    public static String getString(Map<String, Object> values, String key, String defaultValue) {
        Object value = values.get(key.toUpperCase());
        if (value instanceof String) {
            return (String) value;
        }

        return defaultValue;
    }

    public static int getInteger(Map<String, Object> values, String key, int defaultValue) {
        Object value = values.get(key.toUpperCase());
        if (value instanceof Integer) {
            return (Integer) value;
        }

        if (value instanceof Long) {
            return (int) value;
        }

        return defaultValue;
    }

    public static long getLong(Map<String, Object> values, String key, long defaultValue) {
        Object value = values.get(key.toUpperCase());
        if (value instanceof Long) {
            return (Long) value;
        }

        if (value instanceof Integer) {
            return (Integer) value;
        }

        return defaultValue;
    }

    public static JsonObject getJsonObject(Map<String, Object> values, String key, JsonObject defaultValue) {
        Object value = values.get(key.toUpperCase());
        if (value instanceof String) {
            return new JsonObject((String) value);
        }

        return defaultValue;
    }

    public static JsonArray getJsonArray(Map<String, Object> values, String key, JsonArray defaultValue) {
        Object value = values.get(key.toUpperCase());
        if (value instanceof String) {
            return new JsonArray((String) value);
        }

        return defaultValue;
    }
}
