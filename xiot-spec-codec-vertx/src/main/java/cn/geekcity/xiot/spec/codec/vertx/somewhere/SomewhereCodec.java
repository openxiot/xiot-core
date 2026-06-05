package cn.geekcity.xiot.spec.codec.vertx.somewhere;

import cn.geekcity.xiot.spec.where.Somewhere;
import cn.geekcity.xiot.spec.where.Where;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public class SomewhereCodec {

    private SomewhereCodec() {
    }

    public static List<Somewhere> decode(List<JsonObject> list) {
        return list.stream().map(SomewhereCodec::decode).collect(Collectors.toList());
    }

    public static Somewhere decode(JsonObject object) {
        if (object == null) {
            return null;
        }

        String where = object.getString("where", null);
        String spaceId = object.getString("spaceId", null);
        int index = object.getInteger("index", -1);

        return new Somewhere(Where.of(where), spaceId, index);
    }

    public static List<Somewhere> decode(JsonArray array) {
        List<Somewhere> list = new ArrayList<>();

        if (array != null) {
            list = array.stream()
                    .filter(x -> x instanceof JsonObject)
                    .map(x -> SomewhereCodec.decode((JsonObject) x))
                    .collect(Collectors.toList());
        }

        return list;
    }

    public static JsonObject encode(Somewhere s) {
        JsonObject o = new JsonObject();

        if (s.where() != null) {
            o.put("where", s.where().toString());
        }

        if (s.spaceId() != null) {
            o.put("spaceId", s.spaceId());
        }

        if (s.index() >= 0) {
            o.put("index", s.index());
        }

        return o;
    }

    public static JsonArray encode(Collection<Somewhere> list) {
        List<JsonObject> array = list.stream()
                .map(SomewhereCodec::encode)
                .collect(Collectors.toList());
        return new JsonArray(array);
    }
}