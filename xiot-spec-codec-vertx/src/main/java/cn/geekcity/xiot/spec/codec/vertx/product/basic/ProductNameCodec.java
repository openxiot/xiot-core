package cn.geekcity.xiot.spec.codec.vertx.product.basic;

import cn.geekcity.xiot.spec.codec.vertx.name.LocalizedNameCodec;
import cn.geekcity.xiot.spec.product.basic.ProductName;
import io.vertx.core.json.JsonObject;

public class ProductNameCodec {

    private ProductNameCodec() {
    }

    public static ProductName decode(JsonObject o) {
        ProductName x = new ProductName();
        x.original(LocalizedNameCodec.decode(o.getJsonObject("original")));
        x.candidate(LocalizedNameCodec.decodeArray(o.getJsonArray("candidate")));
        return x;
    }

    public static JsonObject encode(ProductName x) {
        return new JsonObject()
                .put("original", LocalizedNameCodec.encode(x.original()))
                .put("candidate", LocalizedNameCodec.encodeArray(x.candidate()));
    }
}
