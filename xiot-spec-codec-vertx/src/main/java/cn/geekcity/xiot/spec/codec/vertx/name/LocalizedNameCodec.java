package cn.geekcity.xiot.spec.codec.vertx.name;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.name.LocalizedName;
import io.vertx.core.json.JsonArray;

import java.util.ArrayList;
import java.util.List;

public class LocalizedNameCodec {

    private LocalizedNameCodec() {
    }

    public static LocalizedName decode(Object o) {
        return new LocalizedName(DescriptionCodec.decode(o));
    }

    public static List<LocalizedName> decodeArray(JsonArray array) {
        List<LocalizedName> list = new ArrayList<>();

        for (Object o : array) {
            list.add(LocalizedNameCodec.decode(o));
        }

        return list;
    }

    public static Object encode(LocalizedName original) {
        return DescriptionCodec.encode(original.value());
    }

    public static JsonArray encodeArray(List<LocalizedName> candidate) {
        JsonArray array = new JsonArray();

        for (LocalizedName name : candidate) {
            array.add(LocalizedNameCodec.encode(name));
        }

        return array;
    }
}
