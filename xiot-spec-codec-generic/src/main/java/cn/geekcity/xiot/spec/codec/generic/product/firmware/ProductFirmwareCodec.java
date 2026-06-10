package cn.geekcity.xiot.spec.codec.generic.product.firmware;

import cn.geekcity.xiot.spec.codec.generic.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.generic.by.UpdaterCodec;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmware;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductFirmwareCodec {

    private ProductFirmwareCodec() {
    }

    public static List<ProductFirmware> decode(JSONArray array) {
        List<ProductFirmware> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductFirmware> list) {
        List<JSONObject> array = new ArrayList<>();

        for (ProductFirmware item : list) {
            array.add(ProductFirmwareCodec.encode(item));
        }

        return new JSONArray(array);
    }

    public static ProductFirmware decode(JSONObject o) {
        return new ProductFirmware()
                .name(o.getString("name"))
                .description(o.getString("description"))
                .type(ProductFirmware.Type.of(o.getString("type")))
                .creator(CreatorCodec.decode(o.getJSONObject("creator")))
                .updater(UpdaterCodec.decode(o.getJSONObject("updater")));
    }

    public static JSONObject encode(ProductFirmware x) {
        JSONObject o = new JSONObject()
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
