package cn.geekcity.xiot.spec.codec.vertx.definition.type;

import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import io.vertx.core.json.JsonArray;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ActionTypeCodec {

    private ActionTypeCodec() {

    }

    public static List<ActionType> decode(JsonArray array) {
        if (array == null) {
            return null;
        }
        return array.stream()
                .filter(x -> x instanceof String)
                .map(x -> ActionType.parse((String)x))
                .collect(Collectors.toList());
    }

    public static JsonArray encode(List<ActionType> list) {
        return new JsonArray(list.stream().map(Urn::toString).collect(Collectors.toList()));
    }
}