package cn.geekcity.xiot.spec.codec.generic.operation;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ArgumentOperationCodec {

    private ArgumentOperationCodec() {
    }

    public static List<ArgumentOperation> decode(JSONArray array) {
        List<ArgumentOperation> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                Object o = array.get(i);

                if (o instanceof Integer) {
                    list.add(decode((Integer) o));
                    continue;
                }

                if (o instanceof JSONObject) {
                    list.add(decodeItem((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static ArgumentOperation decode(int piid) {
        return new ArgumentOperation(piid);
    }

    public static Collection<ArgumentOperation> decode(JSONObject o) {
        List<ArgumentOperation> arguments = new ArrayList<>();

        for (Map.Entry<String, Object> entry : o.toMap().entrySet()) {
            String k = entry.getKey();
            Object v = entry.getValue();

            if (k.startsWith("#")) {
                String iid = k.substring(1);

                if (v instanceof List<?>) {
                    arguments.add(decodeArgument(iid, (List<?>) v));
                }
            }
        }

        return arguments;
    }

    private static ArgumentOperation decodeArgument(String piid, List<?> values) {
        return decodeArgument(Integer.parseInt(piid), values);
    }

    private static ArgumentOperation decodeArgument(int piid, List<?> values) {
        return new ArgumentOperation(piid, values);
    }

    public static ArgumentOperation decodeItem(JSONObject o) {
        int piid = o.optInt(Spec.PIID);
        JSONArray values = o.optJSONArray(Spec.VALUES);

        List<Object> list = null;
        if (values != null) {
            list = new ArrayList<>();

            for (int i = 0; i < values.length(); i++) {
                list.add(values.get(i));
            }
        }

        return new ArgumentOperation(piid, list);
    }

    public static JSONObject encode(ArgumentOperation argument) throws JSONException {
        JSONObject object = new JSONObject();
        object.put(Spec.PIID, argument.piid());

        if (argument.values() != null) {
            object.put(Spec.VALUES, new JSONArray(argument.values()));
        }

        return object;
    }

    public static Object encode(Collection<ArgumentOperation> list) {
        return encode(false, list);
    }

    public static Object encode(boolean compact, Collection<ArgumentOperation> list) {

        if (compact) {
            JSONObject object = new JSONObject();

            for (ArgumentOperation a : list) {
                object.put("#" + a.piid(), new JSONArray(a.values()));
            }

            return object;
        } else {
            JSONArray array = new JSONArray();

            for (ArgumentOperation a : list) {
                array.put(encode(a));
            }

            return array;
        }
    }
}