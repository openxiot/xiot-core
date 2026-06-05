package cn.geekcity.xiot.spec.codec.vertx.product.resource;

import cn.geekcity.xiot.spec.product.resource.ProductResourceVersion;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProductResourceVersionCodec {

    private ProductResourceVersionCodec() {
    }

    public static List<ProductResourceVersion> decode(JsonArray array) {
        List<ProductResourceVersion> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductResourceVersion> list) {
        return new JsonArray(list.stream().map(ProductResourceVersionCodec::encode).collect(Collectors.toList()));
    }

    public static ProductResourceVersion decode(JsonObject o) {
        return new ProductResourceVersion(ResourceVersionCodec.decode(o))
                .productId(o.getString("productId"))
                .name(o.getString("name"));
    }

    public static JsonObject encode(ProductResourceVersion x) {
        return ResourceVersionCodec.encode(x)
                .put("productId", x.productId())
                .put("name", x.name());
    }
}
