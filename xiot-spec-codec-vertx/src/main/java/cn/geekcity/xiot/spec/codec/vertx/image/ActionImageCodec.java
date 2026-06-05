package cn.geekcity.xiot.spec.codec.vertx.image;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ActionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.image.ActionImage;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ActionImageCodec {

    private ActionImageCodec() {
    }

    private static ActionImage decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        ActionType type = ActionType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(object.getJsonArray(Spec.IN));
        List<Argument> out = ArgumentCodec.decode(object.getJsonArray(Spec.OUT));
        return new ActionImage(iid, type, description, in, out);
    }

    public static List<ActionImage> decode(JsonArray array) {
        List<ActionImage> actions = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                actions.add(decode(array.getJsonObject(i)));
            }
        }

        return actions;
    }

    public static JsonObject encode(ActionImage action) {
        return ActionCodec.encode(action);
    }
}