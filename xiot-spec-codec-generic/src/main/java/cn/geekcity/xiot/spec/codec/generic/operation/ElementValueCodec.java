package cn.geekcity.xiot.spec.codec.generic.operation;

import java.util.List;
import org.json.JSONArray;

public class ElementValueCodec {

    private ElementValueCodec() {
    }

    public static List<?> decode(JSONArray array) {
        return array.toList();
    }

    public static JSONArray encode(List<?> value) {
        return new JSONArray(value);
    }
}
