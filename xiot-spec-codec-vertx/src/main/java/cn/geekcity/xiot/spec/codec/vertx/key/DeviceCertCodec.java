package cn.geekcity.xiot.spec.codec.vertx.key;

import cn.geekcity.xiot.spec.key.DeviceCert;
import io.vertx.core.json.JsonObject;

public final class DeviceCertCodec {

    private DeviceCertCodec() {
    }

    public static JsonObject encode(DeviceCert certificate) {
        return new JsonObject()
                .put("productId", certificate.productId())
                .put("serialNumber", certificate.serialNumber())
                .put("key", certificate.key())
                .put("cert", certificate.cert())
                ;
    }

    public static DeviceCert decode(JsonObject o) {
        return new DeviceCert(
                o.getString("productId", ""),
                o.getString("serialNumber", ""),
                o.getString("key", ""),
                o.getString("cert", "")
        );
    }
}
