package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ActionCodec {

    private ActionCodec() {
    }

    public static Action decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        ActionType type = ActionType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(object.getJsonArray(Spec.IN));
        List<Argument> out = ArgumentCodec.decode(object.getJsonArray(Spec.OUT));
        return new Action(iid, type, description, in, out);
    }

    public static List<Action> decode(JsonArray array) {
        if (array == null) {
            return new ArrayList<>();
        }

        return array.stream()
                .filter(x -> x instanceof JsonObject)
                .map(x -> decode((JsonObject) x))
                .collect(Collectors.toList());
    }

    public static JsonObject encode(Action action) {
        JsonObject o = new JsonObject()
                .put(Spec.IID, action.iid())
                .put(Spec.TYPE, action.type().toString());

        if (!action.description().isEmpty()) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(action.description()));
        }

        if (!action.in().isEmpty()) {
            o.put(Spec.IN, ArgumentCodec.encode(action.in().values()));
        }

        if (!action.out().isEmpty()) {
            o.put(Spec.OUT, ArgumentCodec.encode(action.out().values()));
        }

        return o;
    }
}