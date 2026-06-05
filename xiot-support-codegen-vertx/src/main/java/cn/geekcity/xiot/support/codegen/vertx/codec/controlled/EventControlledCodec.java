package cn.geekcity.xiot.support.codegen.vertx.codec.controlled;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.EventControlled;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EventControlledCodec {

    private EventControlledCodec() {
    }

    public static Event decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        EventType type = EventType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(object.getJsonArray(Spec.ARGUMENTS));
        return new EventControlled(iid, type, description, arguments);
    }

    public static List<Event> decode(JsonArray array) {
        List<Event> events = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                events.add(decode(array.getJsonObject(i)));
            }
        }

        return events;
    }
}
