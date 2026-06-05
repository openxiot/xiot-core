package cn.geekcity.xiot.spec.codec.generic.product.resource;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.product.resource.ProductResource;
import cn.geekcity.xiot.spec.product.resource.ResourceVersion;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProductResourceCodec {

    private ProductResourceCodec() {
    }

    public static List<ProductResource> decode(JSONArray array) {
        List<ProductResource> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductResource> resources) {
        List<JSONObject> list = new ArrayList<>();

        for (ProductResource resource : resources) {
            list.add(ProductResourceCodec.encode(resource));
        }

        return new JSONArray(list);
    }

    public static ProductResource decode(JSONObject o) {
        List<ResourceVersion> versions = ResourceVersionCodec.decode(o.optJSONArray("versions"));
        String name = o.optString("name", null);
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        String productId = o.optString("productId", null);
        JSONObject extra = o.optJSONObject("extra");
        return new ProductResource()
                .extra(extra.toMap())
                .name(name)
                .description(description)
                .productId(productId)
                .versions(versions);
    }

    public static JSONObject encode(ProductResource x) {
        return new JSONObject()
                .put("name", x.name())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()))
                .put("productId", x.productId())
                .put("versions", ResourceVersionCodec.encode(x.versions()))
                .put("extra", new JSONObject(x.extra()));
    }
}
