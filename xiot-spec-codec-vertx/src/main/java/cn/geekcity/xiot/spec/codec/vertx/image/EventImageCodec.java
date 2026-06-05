package cn.geekcity.xiot.spec.codec.vertx.image;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.EventCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.image.EventImage;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class EventImageCodec {

    private EventImageCodec() {
    }

    public static EventImage decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        EventType type = EventType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(object.getJsonArray(Spec.ARGUMENTS));
        return new EventImage(iid, type, description, arguments);
    }

    public static List<EventImage> decode(JsonArray array) {
        List<EventImage> events = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                events.add(decode(array.getJsonObject(i)));
            }
        }

        return events;
    }

    public static JsonObject encode(EventImage event) {
        return EventCodec.encode(event);
    }
}