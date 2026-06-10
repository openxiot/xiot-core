package cn.geekcity.xiot.spec.codec.vertx.product.firmware;

import cn.geekcity.xiot.spec.codec.vertx.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.vertx.by.UpdaterCodec;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmware;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProductFirmwareCodec {

    private ProductFirmwareCodec() {
    }

    public static List<ProductFirmware> decode(JsonArray array) {
        List<ProductFirmware> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductFirmware> resources) {
        return new JsonArray(resources.stream().map(ProductFirmwareCodec::encode).collect(Collectors.toList()));
    }

    public static ProductFirmware decode(JsonObject o) {
        return new ProductFirmware()
                .name(o.getString("name", null))
                .description(o.getString("description"))
                .type(ProductFirmware.Type.of(o.getString("type")))
                .creator(CreatorCodec.decode(o.getJsonObject("creator")))
                .updater(UpdaterCodec.decode(o.getJsonObject("updater")));
    }

    public static JsonObject encode(ProductFirmware x) {
        JsonObject o = new JsonObject()
                .put("name", x.name())
                .put("description", x.description())
                .put("type", x.type().toString());

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if(x.updater()!=null){
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }
}
