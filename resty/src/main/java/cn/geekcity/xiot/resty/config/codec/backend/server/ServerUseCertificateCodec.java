package cn.geekcity.xiot.resty.config.codec.backend.server;

import cn.geekcity.xiot.resty.config.typedef.backend.server.ServerUseCertificate;
import io.vertx.core.json.JsonObject;

public class ServerUseCertificateCodec {

    public static ServerUseCertificate decode(JsonObject o) {
        if (o != null) {
            String host = o.getString("host", "localhost");
            int port = o.getInteger("port", 0);
            int timeout = o.getInteger("timeout", 0);
            return new ServerUseCertificate(host, port, timeout);
        } {
            return null;
        }
    }

    public static JsonObject encode(ServerUseCertificate x) {
        return new JsonObject()
                .put("host", x.host())
                .put("port", x.port())
                .put("timeout", x.timeout());
    }
}
