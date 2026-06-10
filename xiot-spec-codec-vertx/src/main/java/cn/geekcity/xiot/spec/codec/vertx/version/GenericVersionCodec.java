package cn.geekcity.xiot.spec.codec.vertx.version;

import cn.geekcity.xiot.spec.version.GenericVersion;
import io.vertx.core.json.JsonObject;

public class GenericVersionCodec {

    private GenericVersionCodec() {
    }


    public static GenericVersion decode(JsonObject o) {
        return new GenericVersion()
                .name(o.getString("name"))
                .code(o.getInteger("code"));
    }

    public static JsonObject encode(GenericVersion x) {
        return new JsonObject()
                .put("name", x.name())
                .put("code", x.code());
    }
}
