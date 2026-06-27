package cn.geekcity.xiot.spec.codec.vertx.product.basic;

import cn.geekcity.xiot.spec.codec.vertx.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.vertx.by.UpdaterCodec;
import cn.geekcity.xiot.spec.codec.vertx.name.LocalizedNameCodec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.product.basic.ProductBasic;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class ProductBasicCodec {

    private ProductBasicCodec() {
    }

    private static List<String> decodeList(JsonArray values) {
        List<String> list = new ArrayList<>();

        if (values != null) {
            for (Object o : values) {
                if (o instanceof String) {
                    list.add((String) o);
                }
            }
        }

        return list;
    }

    public static ProductBasic decode(JsonObject o) {
        ProductBasic product = new ProductBasic()
                .id(o.getString("id"))
                .organization(o.getString("organization"))
                .model(o.getString("model"))
                .icon(o.getString("icon"))
                .name(LocalizedNameCodec.decode(o.getJsonObject("name")))
                .alias(LocalizedNameCodec.decodeArray(o.getJsonArray("alias")))
                .upgrade(decodeList(o.getJsonArray("upgrade")))
                .protocol(o.getString("protocol"))
                .lifecycle(o.getString("lifecycle"))
                .naming(decodeList(o.getJsonArray("naming")))
                .creator(CreatorCodec.decode(o.getJsonObject("creator")))
                .updater(UpdaterCodec.decode(o.getJsonObject("updater")));

        String template = o.getString("template", null);
        if (template != null) {
            DeviceType type = new DeviceType(template);
            if (! type.invalid()) {
                product.template(type);
            }
        }

        return product;
    }

    public static JsonObject encode(ProductBasic x) {
        if (x.template() == null) {
            System.out.println("===> template is null !!!!");
        }

        JsonObject o = new JsonObject()
                .put("id", x.id())
                .put("organization", x.organization())
                .put("model", x.model())
                .put("template", x.template().toString())
                .put("icon", x.icon())
                .put("name", LocalizedNameCodec.encode(x.name()))
                .put("alias", LocalizedNameCodec.encodeArray(x.alias()))
                .put("upgrade", x.upgrade())
                .put("protocol", x.protocol())
                .put("lifecycle", x.lifecycle().toString())
                .put("naming", x.naming());

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if(x.updater()!=null){
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    public static List<ProductBasic> decode(JsonArray array) {
        List<ProductBasic> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductBasic> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductBasic o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
