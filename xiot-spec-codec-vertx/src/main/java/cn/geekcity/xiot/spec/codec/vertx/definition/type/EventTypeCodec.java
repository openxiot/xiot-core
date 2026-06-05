package cn.geekcity.xiot.spec.codec.vertx.definition.type;

import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import io.vertx.core.json.JsonArray;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class EventTypeCodec {

    private EventTypeCodec() {

    }

    public static List<EventType> decode(JsonArray array) {
        if (array == null) {
            return null;
        }
        return array.stream()
                .filter(x -> x instanceof String)
                .map(x -> EventType.parse((String)x))
                .collect(Collectors.toList());
    }

    public static JsonArray encode(List<EventType> list) {
        return new JsonArray(list.stream().map(Urn::toString).collect(Collectors.toList()));
    }
}