package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.instance.Element;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public final class ElementCodec {

    private ElementCodec() {
    }

    public static Element decode(JsonObject o) {
        int piid = o.getInteger(Spec.IID, 0);
        int min = 0;
        int max = 0;

        JsonArray size = o.getJsonArray(Spec.SIZE, null);
        if (size != null) {
            if (size.size() == 2) {
                min = size.getInteger(0);
                max = size.getInteger(1);
            }
        }

        return new Element(piid, min, max);
    }

    public static JsonObject encode(Element def) {
        JsonObject object = new JsonObject();
        object.put(Spec.IID, def.iid());

        if (def.maxSize() > 0) {
            JsonArray size = new JsonArray();
            size.add(def.minSize());
            size.add(def.maxSize());
            object.put(Spec.SIZE, size);
        }

        return object;
    }
}