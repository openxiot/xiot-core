package cn.geekcity.xiot.spec.image;

import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.status.Status;

import java.util.List;
import java.util.Map;

public class EventImage extends Event {

    public EventImage(int iid, EventType type, Map<String, String> description, List<Argument> arguments) {
        super(iid, type, description, arguments);
    }

    public void tryEventOccurred(EventOperation o, Map<Integer, Property<?>> properties) {
        o.status(Status.COMPLETED);

        for (Argument spec : this.arguments().values()) {
            ArgumentOperation v = o.arguments().get(spec.piid());
            if (spec.minRepeat() > 0 && v == null) {
                o.status(Status.EVENT_ARGUMENTS_ERROR);
                o.description("event arguments error");
                break;
            }

            Property<?> property = properties.get(spec.piid());
            if (! property.trySetValues(v.values())) {
                o.status(Status.EVENT_ARGUMENTS_ERROR);
                o.description("event arguments error");
                break;
            }
        }
    }
}