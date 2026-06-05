package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public final class ArgumentOperationCodec {

    private ArgumentOperationCodec() {
    }

    public static List<ArgumentOperation> decode(JsonArray array) {
        List<ArgumentOperation> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                Object o = array.getValue(i);

                if (o instanceof Integer) {
                    list.add(decode((Integer) o));
                    continue;
                }

                if (o instanceof JsonObject) {
                    list.add(decodeItem((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static ArgumentOperation decode(int piid) {
        return new ArgumentOperation(piid);
    }

    public static Collection<ArgumentOperation> decode(JsonObject o) {
        List<ArgumentOperation> arguments = new ArrayList<>();

        o.getMap().forEach((k, v) -> {
            if (k.startsWith("#")) {
                String iid = k.substring(1);

                if (v instanceof List<?>) {
                    arguments.add(decodeArgument(iid, (List<?>) v));
                }
            }
        });

        return arguments;
    }

    public static ArgumentOperation decodeItem(JsonObject o) {
        int piid = o.getInteger(Spec.PIID, 0);
        JsonArray values = o.getJsonArray(Spec.VALUES, new JsonArray());
        return decodeArgument(piid, values.getList());
    }

    private static ArgumentOperation decodeArgument(String piid, List<?> values) {
        return decodeArgument(Integer.parseInt(piid), values);
    }

    private static ArgumentOperation decodeArgument(int piid, List<?> values) {
        return new ArgumentOperation(piid, values);
    }

    public static JsonObject encode(ArgumentOperation argument) {
        JsonObject object = new JsonObject();
        object.put(Spec.PIID, argument.piid());

        if (argument.values() != null) {
            object.put(Spec.VALUES, new JsonArray(argument.values()));
        }

        return object;
    }

    public static Object encode(Collection<ArgumentOperation> list) {
        return encode(false, list);
    }

    public static Object encode(boolean compact, Collection<ArgumentOperation> list) {
        if (compact) {
            JsonObject object = new JsonObject();

            for (ArgumentOperation a : list) {
                object.put("#" + a.piid(), new JsonArray(a.values()));
            }

            return object;
        } else {
            JsonArray array = new JsonArray();

            for (ArgumentOperation a : list) {
                array.add(encode(a));
            }

            return array;
        }
    }
}