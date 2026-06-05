package cn.geekcity.xiot.spec.codec.fastjson.key;

import cn.geekcity.xiot.spec.key.DeviceCertificate;
import com.alibaba.fastjson.JSONObject;

public final class DeviceCertificateCodec {

    private DeviceCertificateCodec() {
    }

    public static JSONObject encode(DeviceCertificate certificate) {
        return new JSONObject()
                .fluentPut("did", certificate.did())
                .fluentPut("key", certificate.key())
                .fluentPut("cert", certificate.cert())
                .fluentPut("productId", certificate.productId())
                ;
    }

    public static DeviceCertificate decode(JSONObject o) {
        return new DeviceCertificate(
                o.getString("productId"),
                o.getString("did"),
                o.getString("key"),
                o.getString("cert")
        );
    }
}
