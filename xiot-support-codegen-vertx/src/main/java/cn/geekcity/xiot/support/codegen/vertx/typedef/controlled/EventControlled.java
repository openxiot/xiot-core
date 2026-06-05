package cn.geekcity.xiot.support.codegen.vertx.typedef.controlled;

import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.xid.EventID;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class EventControlled extends Event {

    protected Map<String, BiConsumer<EventID, Collection<ArgumentOperation>>> observers = new HashMap<>();

    public EventControlled(int iid, EventType type) {
        super(iid, type);
    }

    public EventControlled(int iid, EventType type, Map<String, String> description, List<Argument> arguments) {
        super(iid, type, description, arguments);
    }

    public void observer(BiConsumer<EventID, Collection<ArgumentOperation>> observer) {
        this.observers.put(observer.toString(), observer);
    }

    public void doOccurred(EventOperation o) {
        observers.forEach((id, observer) -> observer.accept(o.eid(), o.arguments().values()));
    }
}