package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSONArray;

import java.util.Arrays;
import java.util.List;

public class ElementValueCodec {

    private ElementValueCodec() {
    }

    public static List<?> decode(JSONArray array) {
        return Arrays.asList(array.toArray());
    }

    public static JSONArray encode(List<Object> value) {
        return new JSONArray(value);
    }
}
