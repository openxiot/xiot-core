package cn.geekcity.xiot.spec.codec.fastjson.product;

import cn.geekcity.xiot.spec.codec.fastjson.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.product.ProductVersion;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductVersionCodec {

    private ProductVersionCodec() {
    }

    public static JSONObject encode(ProductVersion x) {
        JSONObject o = new JSONObject()
                .fluentPut("lifecycle", x.lifecycle().toString())
                .fluentPut("createAt", x.createAt())
                .fluentPut("productId", x.productId())
                .fluentPut("version", x.version())
                .fluentPut("ltpk", x.ltpk())
                .fluentPut("ltsk", x.ltsk())
                .fluentPut("seed", x.seed())
                .fluentPut("type", x.type().toString());

        if (x.instance() != null) {
            o.put("instance", DeviceInstanceCodec.encode(x.instance()));
        }

        return o;
    }

    public static ProductVersion decode(JSONObject o) {
        ProductVersion version = new ProductVersion()
                .lifecycle(Lifecycle.fromString(o.getString("lifecycle")))
                .createAt(o.getInteger("createAt"))
                .productId(o.getString("productId"))
                .version(o.getInteger("version"))
                .ltpk(o.getString("ltpk"))
                .ltsk(o.getString("ltsk"))
                .seed(o.getString("seed"))
                .type(DeviceType.parse(o.getString("type")));

        if (o.containsKey("instance")) {
            version.instance(DeviceInstanceCodec.decode(o.getJSONObject("instance")));
        }

        return version;
    }

    public static List<ProductVersion> decode(JSONArray array) {
        List<ProductVersion> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                list.add(decode(item));
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductVersion> array) {
        JSONArray list = new JSONArray();

        if (array != null) {
            for (ProductVersion o : array) {
                list.add(encode(o));
            }
        }

        return new JSONArray(list);
    }
}
