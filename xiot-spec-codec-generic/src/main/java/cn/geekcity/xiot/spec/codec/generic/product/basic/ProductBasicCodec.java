package cn.geekcity.xiot.spec.codec.generic.product.basic;

import cn.geekcity.xiot.spec.codec.generic.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.generic.by.UpdaterCodec;
import cn.geekcity.xiot.spec.codec.generic.name.LocalizedNameCodec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.product.basic.ProductBasic;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductBasicCodec {

    private ProductBasicCodec() {
    }

    private static List<String> decodeArray(JSONArray values) {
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

    public static ProductBasic decode(JSONObject o) {
        ProductBasic product = new ProductBasic()
                .id(o.getString("id"))
                .organization(o.getString("organization"))
                .model(o.getString("model"))
                .icon(o.getString("icon"))
                .name(LocalizedNameCodec.decode(o.getJSONObject("name")))
                .alias(LocalizedNameCodec.decodeArray(o.getJSONArray("alias")))
                .upgrade(decodeArray(o.getJSONArray("upgrade")))
                .protocol(o.getString("protocol"))
                .lifecycle(o.getString("lifecycle"))
                .naming(decodeArray(o.getJSONArray("naming")))
                .creator(CreatorCodec.decode(o.getJSONObject("creator")))
                .updater(UpdaterCodec.decode(o.getJSONObject("updater")));

        String template = o.optString("template", null);
        if (template != null) {
            DeviceType type = new DeviceType(template);
            if (! type.invalid()) {
                product.template(type);
            }
        }

        return product;
    }

    public static JSONObject encode(ProductBasic x) {
        if (x.template() == null) {
            System.out.println("===> template is null !!!!");
        }

        JSONObject o = new JSONObject()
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

    public static List<ProductBasic> decode(JSONArray array) {
        List<ProductBasic> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductBasic> array) {
        List<JSONObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductBasic o : array) {
                list.add(encode(o));
            }
        }

        return new JSONArray(list);
    }
}
