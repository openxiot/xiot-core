package cn.geekcity.xiot.spec.codec.fastjson.product;

import cn.geekcity.xiot.spec.codec.fastjson.lifecycle.product.VersionWithLifecycleCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.product.Product;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductCodec {

    private ProductCodec() {
    }

    public static Product decode(JSONObject o) {
        Product product = new Product()
                .id(o.getString("id"))
                .icon(o.getString("icon"))
                .model(o.getString("model"))
                .name(o.getString("name"))
                .organization(o.getString("organization"))
                .key(FastJsonUtil.getStringWithDefault(o, "key", null))
                .cert(FastJsonUtil.getStringWithDefault(o, "cert", null))
                .createAt(o.getInteger("createAt"))
                .createBy(o.getString("createBy"))
                .updateBy(o.getString("updateBy"))
                .updateAt(o.getInteger("updateAt"))
                .template(new DeviceType(o.getString("template")))
                .protocol(o.getString("protocol"));

        JSONArray versions = o.getJSONArray("versions");
        if (versions != null) {
            product.versions(VersionWithLifecycleCodec.decode(versions));
        }

        return product;
    }

    public static JSONObject encode(Product product) {
        JSONObject o = new JSONObject()
                .fluentPut("id", product.id())
                .fluentPut("name", product.name())
                .fluentPut("icon", product.icon())
                .fluentPut("model", product.model())
                .fluentPut("template", product.template().toString())
                .fluentPut("organization", product.organization())
                .fluentPut("key", product.key())
                .fluentPut("cert", product.cert())
                .fluentPut("createBy", product.createBy())
                .fluentPut("createAt", product.createAt())
                .fluentPut("updateBy", product.updateBy())
                .fluentPut("updateAt", product.updateAt())
                .fluentPut("protocol",product.protocol());

        if (product.versions() != null) {
            if (product.versions().size() > 0) {
                o.put("versions", VersionWithLifecycleCodec.encode(product.versions()));
            }
        }

        return o;
    }

    public static List<Product> decode(JSONArray array) {
        List<Product> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                list.add(decode(item));
            }
        }

        return list;
    }

    public static JSONArray encode(List<Product> list) {
        JSONArray array = new JSONArray();

        if (list != null) {
            for (Product product : list) {
                array.add(encode(product));
            }
        }

        return new JSONArray(array);
    }
}
