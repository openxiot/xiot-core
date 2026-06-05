package cn.geekcity.xiot.resty.config.codec.backend.server;

import cn.geekcity.xiot.resty.config.typedef.backend.server.ServerConfig;
import io.vertx.core.json.JsonObject;

public class ServerConfigCodec {

    public static ServerConfig decode(JsonObject o) {
        return new ServerConfig(
                ServerUseCertificateCodec.decode(o.getJsonObject("ssl", null)),
                ServerUseKeypairCodec.decode(o.getJsonObject("keypair", null))
        );
    }

    public static JsonObject encode(ServerConfig x) {
        JsonObject o = new JsonObject();

        if (x.ssl() != null) {
            o.put("ssl", ServerUseCertificateCodec.encode(x.ssl()));
        }

        if (x.keypair() != null) {
            o.put("keypair", ServerUseKeypairCodec.encode(x.keypair()));
        }

        return o;
    }
}
