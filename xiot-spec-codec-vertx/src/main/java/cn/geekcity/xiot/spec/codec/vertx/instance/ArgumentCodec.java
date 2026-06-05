package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.instance.Argument;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ArgumentCodec {

    private ArgumentCodec() {
    }

    public static List<Argument> decode(JsonArray array) {
        List<Argument> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof Integer) {
                    list.add(ArgumentCodec.decode((Integer) o));
                    continue;
                }

                if (o instanceof JsonObject) {
                    list.add(ArgumentCodec.decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static Argument decode(int piid) {
        return new Argument(piid, 1, 1);
    }

    public static Argument decode(JsonObject o) {
        int piid = o.getInteger(Spec.PIID, 0);
        int min = 0;
        int max = 0;

        JsonArray repeat = o.getJsonArray(Spec.REPEAT, null);
        if (repeat != null) {
            if (repeat.size() == 2) {
                min = repeat.getInteger(0);
                max = repeat.getInteger(1);
            }
        }

        return new Argument(piid, min, max);
    }

    public static JsonObject encode(Argument def) {
        JsonObject object = new JsonObject();
        object.put(Spec.PIID, def.piid());

        if (def.maxRepeat() > 0) {
            JsonArray repeat = new JsonArray();
            repeat.add(def.minRepeat());
            repeat.add(def.maxRepeat());
            object.put(Spec.REPEAT, repeat);
        }

        return object;
    }

    public static JsonArray encode(Collection<Argument> list) {
        JsonArray array = new JsonArray();

        for (Argument def : list) {
            array.add(ArgumentCodec.encode(def));
        }

        return array;
    }
}