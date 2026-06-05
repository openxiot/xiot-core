package cn.geekcity.xiot.spec.codec.fastjson.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

public class FastJsonUtil {

    public static Object getObjectWithDefault(JSONObject json, String key, Object defaultValue) {
        if (json.get(key) != null) {
            return json.get(key);
        } else {
            return defaultValue;
        }
    }

    public static String getStringWithDefault(JSONObject json, String key, String defaultValue) {
        if (json.getString(key) != null) {
            return json.getString(key);
        } else {
            return defaultValue;
        }
    }

    public static Integer getIntWithDefault(JSONObject json, String key, Integer defaultValue) {
        if (json.getInteger(key) != null) {
            return json.getInteger(key);
        } else {
            return defaultValue;
        }
    }

    public static Long getLongWithDefault(JSONObject json, String key, Long defaultValue) {
        if (json.getLong(key) != null) {
            return json.getLong(key);
        } else {
            return defaultValue;
        }
    }

    public static Boolean getBooleanWithDefault(JSONObject json, String key, Boolean defaultValue) {
        if (json.getBoolean(key) != null) {
            return json.getBoolean(key);
        } else {
            return defaultValue;
        }
    }

    public static JSONObject getJsonWithDefault(JSONObject json, String key, JSONObject defaultValue) {
        if (json.getJSONObject(key) != null) {
            return json.getJSONObject(key);
        } else {
            return defaultValue;
        }
    }

    public static JSONArray getArrayWithDefault(JSONObject json, String key, JSONArray defaultValue) {
        if (json.getJSONArray(key) != null) {
            return json.getJSONArray(key);
        } else {
            return defaultValue;
        }
    }
}
