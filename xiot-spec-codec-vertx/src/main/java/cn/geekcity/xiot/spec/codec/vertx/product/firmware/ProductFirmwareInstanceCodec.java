package cn.geekcity.xiot.spec.codec.vertx.product.firmware;

import cn.geekcity.xiot.spec.codec.vertx.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.vertx.by.UpdaterCodec;
import cn.geekcity.xiot.spec.codec.vertx.version.GenericVersionCodec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmware;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmwareInstance;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProductFirmwareInstanceCodec {

    private ProductFirmwareInstanceCodec() {
    }

    public static List<ProductFirmwareInstance> decode(JsonArray array) {
        List<ProductFirmwareInstance> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductFirmwareInstance> resourceInstances) {
        return new JsonArray(resourceInstances.stream().map(ProductFirmwareInstanceCodec::encode).collect(Collectors.toList()));
    }

    public static ProductFirmwareInstance decode(JsonObject o) {
        return new ProductFirmwareInstance()
                .lifecycle(Lifecycle.fromString(o.getString("lifecycle")))
                .minUpgradeVersionCode(o.getInteger("minUpgradeVersionCode", 0))
                .version(GenericVersionCodec.decode(o.getJsonObject("version")))
                .type(ProductFirmware.Type.of(o.getString("type")))
                .simple(decodeFirmwareSimple(o.getJsonObject("simple")))
                .creator(CreatorCodec.decode(o.getJsonObject("creator")))
                .updater(UpdaterCodec.decode(o.getJsonObject("updater")))
                ;
    }

    public static JsonObject encode(ProductFirmwareInstance x) {
        JsonObject o = new JsonObject()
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

    private static ProductFirmwareInstance.FirmwareSimple decodeFirmwareSimple(JsonObject o) {
        return new ProductFirmwareInstance.FirmwareSimple()
                .memo(o.getString("memo"))
                .url(o.getString("url"))
                .size(o.getLong("size"))
                .md5(o.getString("md5"));
    }

    private static JsonObject encodeFirmwareSimple(ProductFirmwareInstance.FirmwareSimple x) {
        return new JsonObject()
                .put("memo", x.memo())
                .put("url", x.url())
                .put("size", x.size())
                .put("md5", x.md5());
    }
}
