package cn.geekcity.xiot.spec.codec.vertx.product.manual;

import cn.geekcity.xiot.spec.codec.vertx.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.vertx.by.UpdaterCodec;
import cn.geekcity.xiot.spec.product.manual.ProductManual;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class ProductManualCodec {

    private ProductManualCodec() {
    }

    public static ProductManual decode(JsonObject o) {
        return new ProductManual()
                .pages(decodePages(o.getJsonArray("pages")))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJsonObject("creator")))
                .updater(UpdaterCodec.decode(o.getJsonObject("updater")));
    }

    public static JsonObject encode(ProductManual x) {
        JsonObject o = new JsonObject()
                .put("pages", encodePages(x.pages()))
                .put("lifecycle", x.lifecycle().toString());

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if(x.updater()!=null){
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    public static List<ProductManual> decode(JsonArray array) {
        List<ProductManual> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductManual> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductManual o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }

    private static ProductManual.Page decodePage(JsonObject o) {
        return new ProductManual.Page()
                .index(o.getInteger("index", 0))
                .url(o.getString("url", ""));
    }

    private static JsonObject encodePage(ProductManual.Page x) {
        return new JsonObject()
                .put("index", x.index())
                .put("url", x.url());
    }

    private static List<ProductManual.Page> decodePages(JsonArray array) {
        List<ProductManual.Page> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decodePage((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encodePages(List<ProductManual.Page> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductManual.Page o : array) {
                list.add(encodePage(o));
            }
        }

        return new JsonArray(list);
    }
}
