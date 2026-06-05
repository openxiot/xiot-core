package cn.geekcity.xiot.https.example.resource;

import cn.geekcity.xiot.https.service.handler.resource.HttpResource;
import io.vertx.core.Future;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.json.JsonObject;

public class Hello extends HttpResource {

    public Hello() {
        super("/hello", Method.GET);
    }

    @Override
    public Future<Buffer> get(HttpServerRequest request, Buffer body) {
        JsonObject o = new JsonObject().put("hi", "http service");
        return Future.succeededFuture(o.toBuffer());
    }
}
