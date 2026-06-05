package cn.geekcity.xiot.spec.codec.vertx.product.resource;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.product.resource.ProductResource;
import cn.geekcity.xiot.spec.product.resource.ResourceVersion;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProductResourceCodec {

    private ProductResourceCodec() {
    }

    public static List<ProductResource> decode(JsonArray array) {
        List<ProductResource> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductResource> resources) {
        return new JsonArray(resources.stream().map(ProductResourceCodec::encode).collect(Collectors.toList()));
    }

    public static ProductResource decode(JsonObject o) {
        List<ResourceVersion> versions = ResourceVersionCodec.decode(o.getJsonArray("versions"));
        String name = o.getString("name", null);
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        String productId = o.getString("productId");
        JsonObject extra = o.getJsonObject("extra");
        return new ProductResource()
                .extra(extra.getMap())
                .name(name)
                .description(description)
                .productId(productId)
                .versions(versions);
    }

    public static JsonObject encode(ProductResource x) {
        return new JsonObject()
                .put("name", x.name())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()))
                .put("productId", x.productId())
                .put("versions", ResourceVersionCodec.encode(x.versions()))
                .put("extra", new JsonObject(x.extra()));
    }
}
