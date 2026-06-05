package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Event;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class EventCodec {

    private EventCodec() {
    }

    public static Event decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        EventType type = EventType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(object.getJsonArray(Spec.ARGUMENTS));
        return new Event(iid, type, description, arguments);
    }

    public static List<Event> decode(JsonArray array) {
        if (array == null) {
            return new ArrayList<>();
        }

        return array.stream()
                .filter(x -> x instanceof JsonObject)
                .map(x -> decode((JsonObject) x))
                .collect(Collectors.toList());
    }

    public static JsonObject encode(Event event) {
        JsonObject o = new JsonObject()
                .put(Spec.IID, event.iid())
                .put(Spec.TYPE, event.type().toString());

        if (!event.description().isEmpty()) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(event.description()));
        }

        if (!event.arguments().isEmpty()) {
            o.put(Spec.ARGUMENTS, ArgumentCodec.encode(event.arguments().values()));
        }

        return o;
    }
}