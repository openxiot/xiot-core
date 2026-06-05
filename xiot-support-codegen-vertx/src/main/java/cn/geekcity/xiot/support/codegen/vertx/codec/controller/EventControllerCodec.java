package cn.geekcity.xiot.support.codegen.vertx.codec.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.EventController;
import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public class EventControllerCodec {

    private EventControllerCodec() {
    }

    public static EventController decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        EventType type = EventType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(object.getJsonArray(Spec.ARGUMENTS));
        return new EventController(iid, type, description, arguments);
    }

    public static List<EventController> decode(JsonArray array) {
        List<EventController> events = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                events.add(decode(array.getJsonObject(i)));
            }
        }

        return events;
    }
}
