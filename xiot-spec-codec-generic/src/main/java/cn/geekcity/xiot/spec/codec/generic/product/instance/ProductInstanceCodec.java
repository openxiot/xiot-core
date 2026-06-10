package cn.geekcity.xiot.spec.codec.generic.product.instance;

import cn.geekcity.xiot.spec.codec.generic.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.generic.by.UpdaterCodec;
import cn.geekcity.xiot.spec.product.instance.ProductInstance;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


public class ProductInstanceCodec {

    private ProductInstanceCodec() {
    }

    public static JSONObject encode(ProductInstance x) {
        JSONObject o = new JSONObject()
                .put("type", x.type().toString())
                .put("lifecycle", x.lifecycle().toString());

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if(x.updater()!=null){
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    public static ProductInstance decode(JSONObject o) {
        return new ProductInstance()
                .type(o.getString("type"))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJSONObject("creator")))
                .updater(UpdaterCodec.decode(o.getJSONObject("updater")));
    }

    public static List<ProductInstance> decode(JSONArray array) {
        List<ProductInstance> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductInstance> array) {
        List<JSONObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductInstance o : array) {
                list.add(encode(o));
            }
        }

        return new JSONArray(list);
    }
}
