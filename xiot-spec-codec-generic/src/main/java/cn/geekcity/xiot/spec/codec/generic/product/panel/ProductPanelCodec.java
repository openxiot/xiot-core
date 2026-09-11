package cn.geekcity.xiot.spec.codec.generic.product.panel;

import cn.geekcity.xiot.spec.codec.generic.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.generic.by.UpdaterCodec;
import cn.geekcity.xiot.spec.codec.generic.version.GenericVersionCodec;
import cn.geekcity.xiot.spec.product.controller.ProductPanel;
import org.json.JSONObject;

public class ProductPanelCodec {

    private ProductPanelCodec() {
    }

    public static ProductPanel decode(JSONObject o) {
        ProductPanel x = new ProductPanel()
                .status(ProductPanel.Status.of(o.getString("status")))
                .category(o.getString("category"))
                .type(o.getString("type"))
                .version(GenericVersionCodec.decode(o.getJSONObject("version")))
                .instance(o.getString("instance"))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJSONObject("creator")))
                .updater(UpdaterCodec.decode(o.getJSONObject("updater")));

        switch (x.type()) {
            case WEB:
                x.web(decodeWeb(o.getJSONObject("web")));
                break;

            case MINI_APP:
                x.miniapp(decodeMinapp(o.getJSONObject("miniapp")));
                break;
        }


        return x;
    }

    public static JSONObject encode(ProductPanel x) {
        JSONObject o = new JSONObject()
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

        if(x.updater()!=null){
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    private static ProductPanel.Web decodeWeb(JSONObject o) {
        return new ProductPanel.Web()
                .format(o.optString("format", ""))
                .url(o.optString("url", ""));
    }

    private static JSONObject encodeWeb(ProductPanel.Web x) {
        return new JSONObject()
                .put("format", x.format())
                .put("url", x.url());
    }

    private static ProductPanel.MiniApp decodeMinapp(JSONObject o) {
        return new ProductPanel.MiniApp()
                .appId(o.optString("appId", ""));
    }

    private static JSONObject encodeMiniapp(ProductPanel.MiniApp x) {
        return new JSONObject()
                .put("appId", x.appId());
    }
}
