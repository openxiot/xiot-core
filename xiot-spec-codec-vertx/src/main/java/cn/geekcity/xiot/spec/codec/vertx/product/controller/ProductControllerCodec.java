package cn.geekcity.xiot.spec.codec.vertx.product.controller;

import cn.geekcity.xiot.spec.codec.vertx.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.vertx.by.UpdaterCodec;
import cn.geekcity.xiot.spec.codec.vertx.version.GenericVersionCodec;
import cn.geekcity.xiot.spec.product.controller.ProductController;
import io.vertx.core.json.JsonObject;

public class ProductControllerCodec {

    private ProductControllerCodec() {
    }

    public static ProductController decode(JsonObject o) {
        ProductController x = new ProductController()
                .category(o.getString("category"))
                .type(o.getString("type"))
                .version(GenericVersionCodec.decode(o.getJsonObject("version")))
                .instance(o.getString("instance"))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJsonObject("creator")))
                .updater(UpdaterCodec.decode(o.getJsonObject("updater")));

        JsonObject web = o.getJsonObject("web");
        if (web != null) {
            x.web(decodeWeb(web));
        }

        return x;
    }

    public static JsonObject encode(ProductController x) {
        JsonObject o = new JsonObject()
                .put("category", x.category())
                .put("version", GenericVersionCodec.encode(x.version()))
                .put("instance", x.instance().toString())
                .put("lifecycle", x.lifecycle().toString());

        if (x.type() != null) {
            o.put("type", x.type());
        }

        if (x.web() != null) {
            o.put("web", encodeWeb(x.web()));
        }

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if (x.updater() != null) {
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    private static ProductController.Web decodeWeb(JsonObject o) {
        return new ProductController.Web()
                .format(o.getString("format", ""))
                .url(o.getString("url", ""));
    }

    private static JsonObject encodeWeb(ProductController.Web x) {
        return new JsonObject()
                .put("format", x.format())
                .put("url", x.url());
    }
}
