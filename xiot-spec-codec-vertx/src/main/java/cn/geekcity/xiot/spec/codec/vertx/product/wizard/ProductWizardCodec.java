package cn.geekcity.xiot.spec.codec.vertx.product.wizard;

import cn.geekcity.xiot.spec.codec.vertx.by.CreatorCodec;
import cn.geekcity.xiot.spec.codec.vertx.by.UpdaterCodec;
import cn.geekcity.xiot.spec.product.wizard.ProductWizard;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class ProductWizardCodec {

    private ProductWizardCodec() {
    }

    public static ProductWizard decode(JsonObject o) {
        return new ProductWizard()
                .steps(decodeSteps(o.getJsonArray("steps")))
                .lifecycle(o.getString("lifecycle"))
                .creator(CreatorCodec.decode(o.getJsonObject("creator")))
                .updater(UpdaterCodec.decode(o.getJsonObject("updater")));
    }

    public static JsonObject encode(ProductWizard x) {
        JsonObject o = new JsonObject()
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

    public static List<ProductWizard> decode(JsonArray array) {
        List<ProductWizard> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ProductWizard> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductWizard o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }

    private static ProductWizard.Step decodeStep(JsonObject o) {
        return new ProductWizard.Step()
                .index(o.getInteger("index", 0))
                .image(o.getString("image", ""))
                .description(o.getString("description", ""))
                ;
    }

    private static JsonObject encodeStep(ProductWizard.Step x) {
        return new JsonObject()
                .put("index", x.index())
                .put("image", x.image())
                .put("description", x.description())
                ;
    }

    private static List<ProductWizard.Step> decodeSteps(JsonArray array) {
        List<ProductWizard.Step> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decodeStep((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encodeSteps(List<ProductWizard.Step> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (ProductWizard.Step o : array) {
                list.add(encodeStep(o));
            }
        }

        return new JsonArray(list);
    }
}
