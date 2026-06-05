package cn.geekcity.xiot.spec.codec.generic.instance;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.instance.Element;
import org.json.JSONArray;
import org.json.JSONObject;

public final class ElementCodec {

    private ElementCodec() {
    }

    public static Element decode(JSONObject o) {
        int piid = o.optInt(Spec.IID, 0);
        int min = 0;
        int max = 0;

        JSONArray size = o.optJSONArray(Spec.SIZE);
        if (size != null) {
            if (size.length() == 2) {
                min = size.optInt(0);
                max = size.optInt(1);
            }
        }

        return new Element(piid, min, max);
    }

    public static JSONObject encode(Element def) {
        JSONObject object = new JSONObject();
        object.put(Spec.IID, def.iid());

        if (def.maxSize() > 0) {
            JSONArray size = new JSONArray();
            size.put(def.minSize());
            size.put(def.maxSize());
            object.put(Spec.SIZE, size);
        }

        return object;
    }
}