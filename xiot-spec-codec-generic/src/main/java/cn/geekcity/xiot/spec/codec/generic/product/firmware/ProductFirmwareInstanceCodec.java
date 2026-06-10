package cn.geekcity.xiot.spec.codec.generic.product.firmware;

import cn.geekcity.xiot.spec.codec.generic.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.generic.by.UpdaterCodec;
import cn.geekcity.xiot.spec.codec.generic.version.GenericVersionCodec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmware;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmwareInstance;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductFirmwareInstanceCodec {

    private ProductFirmwareInstanceCodec() {
    }

    public static List<ProductFirmwareInstance> decode(JSONArray array) {
        List<ProductFirmwareInstance> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductFirmwareInstance> list) {
        List<JSONObject> array = new ArrayList<>();

        for (ProductFirmwareInstance item : list) {
            array.add(ProductFirmwareInstanceCodec.encode(item));
        }

        return new JSONArray(array);
    }

    public static ProductFirmwareInstance decode(JSONObject o) {
        return new ProductFirmwareInstance()
                .lifecycle(Lifecycle.fromString(o.getString("lifecycle")))
                .minUpgradeVersionCode(o.getInt("minUpgradeVersionCode"))
                .version(GenericVersionCodec.decode(o.getJSONObject("version")))
                .type(ProductFirmware.Type.of(o.getString("type")))
                .simple(decodeFirmwareSimple(o.getJSONObject("simple")))
                .creator(CreatorCodec.decode(o.getJSONObject("creator")))
                .updater(UpdaterCodec.decode(o.getJSONObject("updater")))
                ;
    }

    public static JSONObject encode(ProductFirmwareInstance x) {
        JSONObject o = new JSONObject()
                .put("lifecycle", x.lifecycle().toString())
                .put("version", GenericVersionCodec.encode(x.version()))
                .put("minUpgradeVersionCode", x.minUpgradeVersionCode())
                .put("type", x.type().toString())
                .put("simple", encodeFirmwareSimple(x.simple()))
                ;

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if(x.updater()!=null){
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    private static ProductFirmwareInstance.FirmwareSimple decodeFirmwareSimple(JSONObject o) {
        return new ProductFirmwareInstance.FirmwareSimple()
                .memo(o.getString("memo"))
                .url(o.getString("url"))
                .size(o.getLong("size"))
                .md5(o.getString("md5"));
    }

    private static JSONObject encodeFirmwareSimple(ProductFirmwareInstance.FirmwareSimple x) {
        return new JSONObject()
                .put("memo", x.memo())
                .put("url", x.url())
                .put("size", x.size())
                .put("md5", x.md5());
    }
}
