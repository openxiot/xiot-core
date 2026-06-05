package cn.geekcity.xiot.spec.codec.vertx.image;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.image.ServiceImage;
import io.vertx.core.json.JsonObject;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class DeviceImageCodec {

    private DeviceImageCodec() {
    }

    public static DeviceImage decode(JsonObject object) {
        Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<ServiceImage> services = ServiceImageCodec.decode(object.getJsonArray(Spec.SERVICES));
        return new DeviceImage(type, description, services);
    }

    public static JsonObject encode(DeviceImage device) {
        return DeviceInstanceCodec.encode(device);
    }
}