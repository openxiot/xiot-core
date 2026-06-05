package cn.geekcity.xiot.support.codegen.vertx.typedef.controller;

import java.util.List;
import java.util.Map;

import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.operation.EventOperation;

public class EventController extends Event {

    public EventController(int iid, EventType type) {
        super();
        super.iid(iid);
        super.type(type);
    }

    public EventController(int iid, EventType type, Map<String, String> description, List<Argument> arguments) {
        super(iid, type, description, arguments);
    }

    public void handleEventOccurred(EventOperation o) {
    }
}
