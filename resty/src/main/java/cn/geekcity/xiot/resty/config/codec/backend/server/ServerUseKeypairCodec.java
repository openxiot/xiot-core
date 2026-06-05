package cn.geekcity.xiot.resty.config.codec.backend.server;

import cn.geekcity.xiot.resty.config.typedef.backend.server.ServerUseKeypair;
import io.vertx.core.json.JsonObject;

public class ServerUseKeypairCodec {

    public static ServerUseKeypair decode(JsonObject o) {
        if (o != null) {
            int port = o.getInteger("port", 0);
            int timeout = o.getInteger("timeout", 0);
            String ltpk = o.getString("ltpk", null);
            String ltsk = o.getString("ltsk", null);
            String seed = o.getString("seed", null);
            return new ServerUseKeypair(port, timeout, ltpk, ltsk, seed);
        } else {
            return null;
        }
    }

    public static JsonObject encode(ServerUseKeypair x) {
        return new JsonObject()
                .put("port", x.port())
                .put("ltpk", x.ltpk())
                .put("ltsk", x.ltsk())
                .put("seed", x.seed())
                .put("timeout", x.timeout());
    }
}
