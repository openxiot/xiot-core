package cn.geekcity.xiot.spec.codec.fastjson.product.resource;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.product.resource.ProductResource;
import cn.geekcity.xiot.spec.product.resource.ResourceVersion;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
        return new JSONArray(resources.stream().map(ProductResourceCodec::encode).collect(Collectors.toList()));
    }

    public static ProductResource decode(JSONObject o) {
        List<ResourceVersion> versions = ResourceVersionCodec.decode(o.getJSONArray("versions"));
        String name = o.getString("name");
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        String productId = o.getString("productId");
        JSONObject extra = o.getJSONObject("extra");
        return new ProductResource()
                .extra(extra.getInnerMap())
                .name(name)
                .description(description)
                .productId(productId)
                .versions(versions);
    }

    public static JSONObject encode(ProductResource x) {
        return new JSONObject()
                .fluentPut("name", x.name())
                .fluentPut(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()))
                .fluentPut("productId", x.productId())
                .fluentPut("versions", ResourceVersionCodec.encode(x.versions()))
                .fluentPut("extra", new JSONObject(x.extra()));
    }
}
