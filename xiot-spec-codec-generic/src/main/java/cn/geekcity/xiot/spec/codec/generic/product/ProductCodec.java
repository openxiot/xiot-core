package cn.geekcity.xiot.spec.codec.generic.product;

import cn.geekcity.xiot.spec.codec.generic.lifecycle.product.VersionWithLifecycleCodec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.product.Product;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductCodec {

    private ProductCodec() {
    }

    public static Product decode(JSONObject o) {
        Product product = new Product()
                .id(o.getString("id"))
                .icon(o.getString("icon"))
                .model(o.getString("model"))
                .name(o.getString("name"))
                .organization(o.getString("organization"))
                .key(o.optString("key", null))
                .cert(o.optString("cert", null))
                .createBy(o.getString("createBy"))
                .updateBy(o.getString("updateBy"))
                .template(new DeviceType(o.getString("template")))
                .protocol(o.getString("protocol"));

        product.createAt(o.optLong("createAt", 0L));
        product.updateAt(o.optLong("updateAt", 0L));

        JSONArray versions = o.getJSONArray("versions");
        if (versions != null) {
            product.versions(VersionWithLifecycleCodec.decode(versions));
        }

        return product;
    }

    public static JSONObject encode(Product product) {
        JSONObject o = new JSONObject()
                .put("id", product.id())
                .put("name", product.name())
                .put("icon", product.icon())
                .put("model", product.model())
                .put("template", product.template().toString())
                .put("organization", product.organization())
                .put("key", product.key())
                .put("cert", product.cert())
                .put("createBy", product.createBy())
                .put("updateBy", product.updateBy())
                .put("protocol",product.protocol());

        if (product.versions() != null) {
            if (!product.versions().isEmpty()) {
                o.put("versions", VersionWithLifecycleCodec.encode(product.versions()));
            }
        }

        if (product.createAt() != null) {
            o.put("createAt", product.createAtTime());
        }

        if (product.updateAt() != null) {
            o.put("updateAt", product.updateAtTime());
        }

        return o;
    }

    public static List<Product> decode(JSONArray array) {
        List<Product> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<Product> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (Product product : list) {
                array.add(encode(product));
            }
        }

        return new JSONArray(array);
    }
}
