package cn.geekcity.xiot.spec.codec.generic.product.basic;

import cn.geekcity.xiot.spec.codec.generic.name.LocalizedNameCodec;
import cn.geekcity.xiot.spec.product.basic.ProductName;
import org.json.JSONObject;

public class ProductNameCodec {

    private ProductNameCodec() {
    }

    public static ProductName decode(JSONObject o) {
        ProductName x = new ProductName();
        x.original(LocalizedNameCodec.decode(o.getJSONObject("original")));
        x.candidate(LocalizedNameCodec.decodeArray(o.getJSONArray("candidate")));
        return x;
    }

    public static JSONObject encode(ProductName x) {
        return new JSONObject()
                .put("original", LocalizedNameCodec.encode(x.original()))
                .put("candidate", LocalizedNameCodec.encodeArray(x.candidate()));
    }
}
