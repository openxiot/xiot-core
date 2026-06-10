package cn.geekcity.xiot.spec.codec.generic.version;

import cn.geekcity.xiot.spec.version.GenericVersion;
import org.json.JSONObject;

public class GenericVersionCodec {

    private GenericVersionCodec() {
    }

    public static GenericVersion decode(JSONObject o) {
        return new GenericVersion()
                .name(o.getString("name"))
                .code(o.getInt("code"));
    }

    public static JSONObject encode(GenericVersion x) {
        return new JSONObject()
                .put("name", x.name())
                .put("code", x.code());
    }
}
