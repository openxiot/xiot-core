package cn.geekcity.xiot.support.codegen.vertx.typedef.controller;

import java.util.List;
import java.util.Map;

import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;

public class ServiceController extends Service {

    private static final String TAG = "ServiceOO";

    public ServiceController(int iid, ServiceType type) {
        super(iid, type);
    }

    public ServiceController(
            int iid,
            ServiceType type,
            Map<String, String> description,
            List<PropertyController<Object>> properties,
            List<ActionController> actions,
            List<EventController> events
    ) {
        super(iid, type);
        super.description(description);

        for (PropertyController<?> p : properties) {
            this.properties().put(p.iid(), p);
        }

        for (Action a : actions) {
            this.actions().put(a.iid(), a);
        }

        for (Event e : events) {
            this.events().put(e.iid(), e);
        }
    }

    public void handlePropertyChanged(PropertyOperation o) throws IotError {
        PropertyController<?> p = (PropertyController<?>) (this.properties().get(o.pid().piid()));
        if (p != null) {
            p.handlePropertyChanged(o);
        } else {
            throw new IotError(Status.PROPERTY_NOT_FOUND, "property not found: " + o.siid());
        }
    }

    public void handleEventOccurred(EventOperation o) {
        EventController e = (EventController) (this.events().get(o.iid()));
        if (e != null) {
            e.handleEventOccurred(o);
        } else {
            throw new IllegalArgumentException("update failed, property not found: " + o.iid());
        }
    }
}
