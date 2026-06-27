package cn.geekcity.xiot.spec.codec.generic.name;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.name.LocalizedName;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

public class LocalizedNameCodec {

    private LocalizedNameCodec() {
    }

    public static LocalizedName decode(Object o) {
        return new LocalizedName(DescriptionCodec.decode(o));
    }

    public static List<LocalizedName> decodeArray(JSONArray array) {
        List<LocalizedName> list = new ArrayList<>();

        for (Object o : array) {
            list.add(LocalizedNameCodec.decode(o));
        }

        return list;
    }

    public static Object encode(LocalizedName original) {
        return DescriptionCodec.encode(original.value());
    }

    public static JSONArray encodeArray(List<LocalizedName> candidate) {
        JSONArray array = new JSONArray();

        for (LocalizedName name : candidate) {
            array.put(LocalizedNameCodec.encode(name));
        }

        return array;
    }
}
