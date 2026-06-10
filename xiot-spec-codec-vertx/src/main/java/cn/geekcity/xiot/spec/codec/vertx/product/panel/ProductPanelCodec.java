package cn.geekcity.xiot.spec.codec.vertx.product.panel;

import cn.geekcity.xiot.spec.codec.vertx.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.vertx.by.UpdaterCodec;
import cn.geekcity.xiot.spec.codec.vertx.version.GenericVersionCodec;
import cn.geekcity.xiot.spec.product.panel.ProductPanel;
import io.vertx.core.json.JsonObject;

public class ProductPanelCodec {

    private ProductPanelCodec() {
    }

    public static ProductPanel decode(JsonObject o) {
        ProductPanel x = new ProductPanel()
                .status(ProductPanel.Status.of(o.getString("status")))
                .category(o.getString("category"))
                .type(o.getString("type"))
                .version(GenericVersionCodec.decode(o.getJsonObject("version")))
                .instance(o.getString("instance"))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJsonObject("creator")))
                .updater(UpdaterCodec.decode(o.getJsonObject("updater")));

        switch (x.type()) {
            case WEB:
                x.web(decodeWeb(o.getJsonObject("web")));
                break;

            case MINI_APP:
                x.miniapp(decodeMinapp(o.getJsonObject("miniapp")));
                break;
        }

        return x;
    }

    public static JsonObject encode(ProductPanel x) {
        JsonObject o = new JsonObject()
                .put("status", x.status().toString())
                .put("category", x.category())
                .put("type", x.type().toString())
                .put("version", GenericVersionCodec.encode(x.version()))
                .put("instance", x.instance().toString())
                .put("lifecycle", x.lifecycle().toString());

        switch (x.type()) {
            case WEB:
                o.put("web", encodeWeb(x.web()));
                break;

            case MINI_APP:
                o.put("miniapp", encodeMiniapp(x.miniapp()));
                break;
        }

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if (x.updater() != null) {
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    private static ProductPanel.Web decodeWeb(JsonObject o) {
        return new ProductPanel.Web()
                .format(o.getString("format", ""))
                .url(o.getString("url", ""));
    }

    private static JsonObject encodeWeb(ProductPanel.Web x) {
        return new JsonObject()
                .put("format", x.format())
                .put("url", x.url());
    }

    private static ProductPanel.MiniApp decodeMinapp(JsonObject o) {
        return new ProductPanel.MiniApp()
                .appId(o.getString("appId", ""));
    }

    private static JsonObject encodeMiniapp(ProductPanel.MiniApp x) {
        return new JsonObject()
                .put("appId", x.appId());
    }
}
