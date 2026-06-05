package cn.geekcity.xiot.support.codegen.vertx.codec.controlled;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.ActionControlled;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ActionControlledCodec {

    private ActionControlledCodec() {
    }

    private static Action decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        ActionType type = ActionType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(object.getJsonArray(Spec.IN));
        List<Argument> out = ArgumentCodec.decode(object.getJsonArray(Spec.OUT));
        return new ActionControlled(iid, type, description, in, out);
    }

    public static List<Action> decode(JsonArray array) {
        List<Action> actions = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                actions.add(decode(array.getJsonObject(i)));
            }
        }

        return actions;
    }
}
