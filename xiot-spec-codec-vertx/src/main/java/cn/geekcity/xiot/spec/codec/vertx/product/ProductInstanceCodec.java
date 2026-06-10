package cn.geekcity.xiot.spec.codec.vertx.product;

import cn.geekcity.xiot.spec.codec.vertx.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.vertx.by.UpdaterCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.product.ProductInstance;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;


public class ProductInstanceCodec {

    private ProductInstanceCodec() {
    }

    public static JsonObject encode(ProductInstance x) {
        JsonObject o = new JsonObject()
                .put("type", x.type().toString())
                .put("lifecycle", x.lifecycle().toString());

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if(x.updater()!=null){
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    public static ProductInstance decode(JsonObject o) {
        return new ProductInstance()
                .type(o.getString("type"))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJsonObject("creator")))
                .updater(UpdaterCodec.decode(o.getJsonObject("updater")));
    }

    public static List<ProductInstance> decode(JsonArray array) {
        List<ProductInstance> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductInstance> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductInstance o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
