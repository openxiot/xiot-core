package cn.geekcity.xiot.spec.codec.generic.product;

import cn.geekcity.xiot.spec.codec.generic.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.product.ProductVersion;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductVersionCodec {

    private ProductVersionCodec() {
    }

    public static JSONObject encode(ProductVersion x) {
        JSONObject o = new JSONObject()
                .put("lifecycle", x.lifecycle().toString())
                .put("createAt", x.createAt())
                .put("productId", x.productId())
                .put("version", x.version())
                .put("ltpk", x.ltpk())
                .put("ltsk", x.ltsk())
                .put("seed", x.seed())
                .put("type", x.type().toString());

        if (x.instance() != null) {
            o.put("instance", DeviceInstanceCodec.encode(x.instance()));
        }

        if (x.createAt() != null) {
            o.put("createAt", x.createAtTime());
        }

        if (x.updateAt() != null) {
            o.put("updateAt", x.updateAtTime());
        }

        return o;
    }

    public static ProductVersion decode(JSONObject o) {
        ProductVersion version = new ProductVersion()
                .lifecycle(Lifecycle.fromString(o.getString("lifecycle")))
                .productId(o.getString("productId"))
                .version(o.getInt("version"))
                .ltpk(o.getString("ltpk"))
                .ltsk(o.getString("ltsk"))
                .seed(o.getString("seed"))
                .type(DeviceType.parse(o.getString("type")));

        version.createAt(o.optLong("createAt", 0L));
        version.updateAt(o.optLong("updateAt", 0L));

        if (o.has("instance")) {
            version.instance(DeviceInstanceCodec.decode(o.getJSONObject("instance")));
        }

        return version;
    }
    public static List<ProductVersion> decode(JSONArray array) {
        List<ProductVersion> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductVersion> array) {
        List<JSONObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductVersion o : array) {
                list.add(encode(o));
            }
        }

        return new JSONArray(list);
    }
}
