package cn.geekcity.xiot.spec.codec.vertx.product;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.product.ProductVersion;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class ProductVersionCodec {

    private ProductVersionCodec() {
    }

    public static JsonObject encode(ProductVersion x) {
        JsonObject o = new JsonObject()
                .put("lifecycle", x.lifecycle().toString())
                .put("productId", x.productId())
                .put("version", x.version())
                .put("ltpk", x.ltpk())
                .put("ltsk", x.ltsk())
                .put("seed", x.seed())
                .put("type", x.type().toString())
                ;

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

    public static ProductVersion decode(JsonObject o) {
        ProductVersion version = new ProductVersion()
                .lifecycle(Lifecycle.fromString(o.getString("lifecycle")))
                .productId(o.getString("productId"))
                .version(o.getInteger("version"))
                .ltpk(o.getString("ltpk"))
                .ltsk(o.getString("ltsk"))
                .seed(o.getString("seed"))
                .type(DeviceType.parse(o.getString("type")));

        version.createAt(o.getLong("createAt", 0L));
        version.updateAt(o.getLong("updateAt", 0L));

        if (o.containsKey("instance")) {
            version.instance(DeviceInstanceCodec.decode(o.getJsonObject("instance")));
        }

        return version;
    }

    public static List<ProductVersion> decode(JsonArray array) {
        List<ProductVersion> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductVersion> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductVersion o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
