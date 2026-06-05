package cn.geekcity.xiot.spec.codec.generic.instance;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ActionCodec {

    private ActionCodec() {
    }

    private static Action decode(JSONObject object) {
        int iid = object.optInt(Spec.IID, -1);
        ActionType type = ActionType.parse(object.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(object.optJSONArray(Spec.IN));
        List<Argument> out = ArgumentCodec.decode(object.optJSONArray(Spec.OUT));
        return new Action(iid, type, description, in, out);
    }

    public static List<Action> decode(JSONArray array) {
        List<Action> actions = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                actions.add(decode(array.getJSONObject(i)));
            }
        }

        return actions;
    }

    public static JSONObject encode(Action action) {
        JSONObject o = new JSONObject()
                .put(Spec.IID, action.iid())
                .put(Spec.TYPE, action.type().toString());

        if (action.description().size() > 0) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(action.description()));
        }

        if (action.in().size() > 0) {
            o.put(Spec.IN, ArgumentCodec.encode(action.in().values()));
        }

        if (action.out().size() > 0) {
            o.put(Spec.OUT, ArgumentCodec.encode(action.out().values()));
        }

        return o;
    }
}