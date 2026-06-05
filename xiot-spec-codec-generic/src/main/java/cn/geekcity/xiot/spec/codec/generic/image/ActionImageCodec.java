package cn.geekcity.xiot.spec.codec.generic.image;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.generic.instance.ActionCodec;
import cn.geekcity.xiot.spec.codec.generic.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.image.ActionImage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ActionImageCodec {

    private ActionImageCodec() {
    }

    private static ActionImage decode(JSONObject object) {
        int iid = object.optInt(Spec.IID, -1);
        ActionType type = ActionType.parse(object.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(object.optJSONArray(Spec.IN));
        List<Argument> out = ArgumentCodec.decode(object.optJSONArray(Spec.OUT));
        return new ActionImage(iid, type, description, in, out);
    }

    public static List<ActionImage> decode(JSONArray array) {
        List<ActionImage> actions = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                actions.add(decode(array.getJSONObject(i)));
            }
        }

        return actions;
    }

    public static JSONObject encode(ActionImage action) {
        return ActionCodec.encode(action);
    }
}