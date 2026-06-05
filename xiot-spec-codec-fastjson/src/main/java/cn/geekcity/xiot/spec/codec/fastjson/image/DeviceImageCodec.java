package cn.geekcity.xiot.spec.codec.fastjson.image;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.instance.DeviceInstanceCodec;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.image.ServiceImage;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class DeviceImageCodec {

    private DeviceImageCodec() {
    }

    public static DeviceImage decode(JSONObject object) {
        Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<ServiceImage> services = ServiceImageCodec.decode(object.getJSONArray(Spec.SERVICES));
        return new DeviceImage(type, description, services);
    }

    public static JSONObject encode(DeviceImage device) {
        return DeviceInstanceCodec.encode(device);
    }
}