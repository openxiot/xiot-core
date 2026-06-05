package cn.geekcity.xiot.spec.codec.fastjson.image;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.instance.ActionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.instance.ArgumentCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.image.ActionImage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ActionImageCodec {

    private ActionImageCodec() {
    }

    private static ActionImage decode(JSONObject object) {
        int iid = FastJsonUtil.getIntWithDefault(object, Spec.IID, -1);
        ActionType type = ActionType.parse(FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(object.getJSONArray(Spec.IN));
        List<Argument> out = ArgumentCodec.decode(object.getJSONArray(Spec.OUT));
        return new ActionImage(iid, type, description, in, out);
    }

    public static List<ActionImage> decode(JSONArray array) {
        List<ActionImage> actions = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                actions.add(decode(array.getJSONObject(i)));
            }
        }

        return actions;
    }

    public static JSONObject encode(ActionImage action) {
        return ActionCodec.encode(action);
    }
}