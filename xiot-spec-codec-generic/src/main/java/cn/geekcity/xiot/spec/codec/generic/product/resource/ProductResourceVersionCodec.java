package cn.geekcity.xiot.spec.codec.generic.product.resource;

import cn.geekcity.xiot.spec.product.resource.ProductResourceVersion;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductResourceVersionCodec {

    private ProductResourceVersionCodec() {
    }

    public static List<ProductResourceVersion> decode(JSONArray array) {
        List<ProductResourceVersion> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductResourceVersion> list) {
        JSONArray array = new JSONArray();

        for (ProductResourceVersion v : list) {
            array.put(ProductResourceVersionCodec.encode(v));
        }

        return array;
    }

    public static ProductResourceVersion decode(JSONObject o) {
        return new ProductResourceVersion(ResourceVersionCodec.decode(o))
                .productId(o.getString("productId"))
                .name(o.getString("name"));
    }

    public static JSONObject encode(ProductResourceVersion x) {
        return ResourceVersionCodec.encode(x)
                .put("productId", x.productId())
                .put("name", x.name());
    }
}
