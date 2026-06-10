package cn.geekcity.xiot.spec.codec.generic.product.wizard;

import cn.geekcity.xiot.spec.codec.generic.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.generic.by.UpdaterCodec;
import cn.geekcity.xiot.spec.product.wizard.ProductWizard;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductWizardCodec {

    private ProductWizardCodec() {
    }

    public static ProductWizard decode(JSONObject o) {
        return new ProductWizard()
                .steps(decodeSteps(o.getJSONArray("steps")))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJSONObject("creator")))
                .updater(UpdaterCodec.decode(o.getJSONObject("updater")));
    }

    public static JSONObject encode(ProductWizard x) {
        JSONObject o = new JSONObject()
                .put("steps", encodeSteps(x.steps()))
                .put("lifecycle", x.lifecycle().toString());

        if (x.creator() != null) {
            o.put("creator", CreatorCodec.encode(x.creator()));
        }

        if(x.updater()!=null){
            o.put("updater", UpdaterCodec.encode(x.updater()));
        }

        return o;
    }

    public static List<ProductWizard> decode(JSONArray array) {
        List<ProductWizard> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ProductWizard> array) {
        List<JSONObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductWizard o : array) {
                list.add(encode(o));
            }
        }

        return new JSONArray(list);
    }

    private static ProductWizard.Step decodeStep(JSONObject o) {
        return new ProductWizard.Step()
                .index(o.getInt("index"))
                .image(o.getString("image"))
                .description(o.getString("description"))
                ;
    }

    private static JSONObject encodeStep(ProductWizard.Step x) {
        return new JSONObject()
                .put("index", x.index())
                .put("image", x.image())
                .put("description", x.description())
                ;
    }

    private static List<ProductWizard.Step> decodeSteps(JSONArray array) {
        List<ProductWizard.Step> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decodeStep((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encodeSteps(List<ProductWizard.Step> array) {
        List<JSONObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductWizard.Step o : array) {
                list.add(encodeStep(o));
            }
        }

        return new JSONArray(list);
    }
}
