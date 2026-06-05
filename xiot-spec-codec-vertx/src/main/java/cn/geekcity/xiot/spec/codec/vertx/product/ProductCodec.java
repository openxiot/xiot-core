package cn.geekcity.xiot.spec.codec.vertx.product;

import cn.geekcity.xiot.spec.codec.vertx.lifecycle.product.VersionWithLifecycleCodec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.product.Product;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class ProductCodec {

    private ProductCodec() {
    }

    public static Product decode(JsonObject o) {
        Product product = new Product()
                .id(o.getString("id"))
                .icon(o.getString("icon"))
                .model(o.getString("model"))
                .name(o.getString("name"))
                .organization(o.getString("organization"))
                .key(o.getString("key", null))
                .cert(o.getString("cert", null))
                .createBy(o.getString("createBy"))
                .updateBy(o.getString("updateBy"))
                .template(new DeviceType(o.getString("template")))
                .protocol(o.getString("protocol"));

        product.createAt(o.getLong("createAt", 0L));
        product.updateAt(o.getLong("updateAt", 0L));

        JsonArray versions = o.getJsonArray("versions");
        if (versions != null) {
            product.versions(VersionWithLifecycleCodec.decode(versions));
        }

        return product;
    }

    public static JsonObject encode(Product product) {
        JsonObject o = new JsonObject()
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

    public static List<Product> decode(JsonArray array) {
        List<Product> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<Product> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (Product o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
