package cn.geekcity.xiot.spec.codec.fastjson.product.resource;

import cn.geekcity.xiot.spec.product.resource.ProductResourceVersion;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
        return new JSONArray(list.stream().map(ProductResourceVersionCodec::encode).collect(Collectors.toList()));
    }

    public static ProductResourceVersion decode(JSONObject o) {
        return new ProductResourceVersion(ResourceVersionCodec.decode(o))
                .productId(o.getString("productId"))
                .name(o.getString("name"));
    }

    public static JSONObject encode(ProductResourceVersion x) {
        JSONObject o = ResourceVersionCodec.encode(x);
        o.put("productId", x.productId());
        o.put("name", x.name());
        return o;
    }
}
