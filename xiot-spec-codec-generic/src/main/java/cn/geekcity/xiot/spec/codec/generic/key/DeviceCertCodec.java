package cn.geekcity.xiot.spec.codec.generic.key;

import cn.geekcity.xiot.spec.key.DeviceCert;
import org.json.JSONObject;

public final class DeviceCertCodec {

    private DeviceCertCodec() {
    }

    public static JSONObject encode(DeviceCert certificate) {
        return new JSONObject()
                .put("productId", certificate.productId())
                .put("serialNumber", certificate.serialNumber())
                .put("key", certificate.key())
                .put("cert", certificate.cert())
                ;
    }

    public static DeviceCert decode(JSONObject o) {
        return new DeviceCert(
                o.optString("productId", ""),
                o.optString("serialNumber", ""),
                o.optString("key", ""),
                o.optString("cert", "")
        );
    }
}
