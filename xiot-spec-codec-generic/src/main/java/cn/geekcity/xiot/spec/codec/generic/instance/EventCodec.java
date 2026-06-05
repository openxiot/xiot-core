package cn.geekcity.xiot.spec.codec.generic.instance;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Event;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class EventCodec {

    private EventCodec() {
    }

    public static Event decode(JSONObject object) {
        int iid = object.optInt(Spec.IID, -1);
        EventType type = EventType.parse(object.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(object.optJSONArray(Spec.ARGUMENTS));
        return new Event(iid, type, description, arguments);
    }

    public static List<Event> decode(JSONArray array) {
        List<Event> events = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                events.add(decode(array.getJSONObject(i)));
            }
        }

        return events;
    }

    public static JSONObject encode(Event event) {
        JSONObject o = new JSONObject()
                .put(Spec.IID, event.iid())
                .put(Spec.TYPE, event.type().toString());

        if (event.description().size() > 0) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(event.description()));
        }

        if (event.arguments().size() > 0) {
            o.put(Spec.ARGUMENTS, ArgumentCodec.encode(event.arguments().values()));
        }

        return o;
    }
}