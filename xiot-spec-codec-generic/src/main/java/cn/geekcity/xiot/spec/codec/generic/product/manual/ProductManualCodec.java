package cn.geekcity.xiot.spec.codec.generic.product.manual;

import cn.geekcity.xiot.spec.codec.generic.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.generic.by.UpdaterCodec;
import cn.geekcity.xiot.spec.product.manual.ProductManual;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductManualCodec {

    private ProductManualCodec() {
    }

    public static ProductManual decode(JSONObject o) {
        return new ProductManual()
                .pages(decodePages(o.getJSONArray("pages")))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJSONObject("creator")))
                .updater(UpdaterCodec.decode(o.getJSONObject("updater")));
    }

    public static JSONObject encode(ProductManual x) {
        JSONObject o = new JSONObject()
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

    public static List<ProductManual> decode(JSONArray array) {
        List<ProductManual> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductManual> array) {
        List<JSONObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductManual o : array) {
                list.add(encode(o));
            }
        }

        return new JSONArray(list);
    }

    private static ProductManual.Page decodePage(JSONObject o) {
        return new ProductManual.Page()
                .index(o.getInt("index"))
                .url(o.getString("url"));
    }

    private static JSONObject encodePage(ProductManual.Page x) {
        return new JSONObject()
                .put("index", x.index())
                .put("url", x.url());
    }

    private static List<ProductManual.Page> decodePages(JSONArray array) {
        List<ProductManual.Page> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decodePage((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encodePages(List<ProductManual.Page> array) {
        List<JSONObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductManual.Page o : array) {
                list.add(encodePage(o));
            }
        }

        return new JSONArray(list);
    }
}
