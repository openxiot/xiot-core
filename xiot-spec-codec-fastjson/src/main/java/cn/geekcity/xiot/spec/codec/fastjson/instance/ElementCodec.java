package cn.geekcity.xiot.spec.codec.fastjson.instance;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.instance.Element;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

public final class ElementCodec {

    private ElementCodec() {
    }

    public static Element decode(JSONObject o) {
        int piid = o.getInteger(Spec.IID);
        int min = 0;
        int max = 0;

        JSONArray size = o.getJSONArray(Spec.SIZE);
        if (size != null) {
            if (size.size() == 2) {
                min = size.getIntValue(0);
                max = size.getIntValue(1);
            }
        }

        return new Element(piid, min, max);
    }

    public static JSONObject encode(Element def) {
        JSONObject object = new JSONObject();
        object.put(Spec.IID, def.iid());

        if (def.maxSize() > 0) {
            JSONArray size = new JSONArray();
            size.add(def.minSize());
            size.add(def.maxSize());
            object.put(Spec.SIZE, size);
        }

        return object;
    }
}