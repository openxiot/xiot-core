package cn.geekcity.xiot.spec.image;

import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;

import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class ServiceImage extends Service {

    public ServiceImage(int iid, ServiceType type) {
        super(iid, type);
    }

    public ServiceImage(int iid, ServiceType type,
                        Map<String, String> description,
                        List<PropertyImage<Object>> properties,
                        List<ActionImage> actions,
                        List<EventImage> events) {
        super(iid, type);
        super.description(description);

        for (Property<?> p : properties) {
            this.properties().put(p.iid(), p);
        }

        for (Action a : actions) {
            this.actions().put(a.iid(), a);
        }

        for (Event e : events) {
            this.events().put(e.iid(), e);
        }
    }

    public void tryRead(PropertyOperation o) {
        PropertyImage<?> p = (PropertyImage<?>) this.properties().get(o.pid().iid());
        if (p != null) {
            p.tryRead(o);
        } else {
            o.status(Status.PROPERTY_NOT_FOUND);
            o.description("property not found");
        }
    }

    public void checkPropertyValue(PropertyOperation o) {
        PropertyImage<?> p = (PropertyImage<?>) this.properties().get(o.pid().iid());
        if (p != null) {
            p.checkValue(o);
        } else {
            o.status(Status.PROPERTY_NOT_FOUND);
            o.description("property not found");
        }
    }

    public void tryWrite(PropertyOperation o, boolean save) {
        PropertyImage<?> p = (PropertyImage<?>) this.properties().get(o.pid().iid());
        if (p != null) {
            p.tryWrite(o, save, this.properties());
        } else {
            o.status(Status.PROPERTY_NOT_FOUND);
            o.description("property not found");
        }
    }

    public void tryInvoke(ActionOperation o) {
        ActionImage a = (ActionImage) this.actions().get(o.aid().iid());
        if (a != null) {
            a.tryInvoke(o, this.properties());
        } else {
            o.status(Status.ACTION_NOT_FOUND);
            o.description("action not found");
        }
    }

    public void tryEventOccurred(EventOperation o) {
        EventImage e = (EventImage) this.events().get(o.eid().iid());
        if (e != null) {
            e.tryEventOccurred(o, this.properties());
        } else {
            o.status(Status.EVENT_NOT_FOUND);
            o.description("event not found");
        }
    }

    public void update(PropertyOperation o) {
        PropertyImage<?> p = (PropertyImage<?>) this.properties().get(o.pid().piid());
        if (p != null) {
            p.update(o);
        } else {
            o.status(Status.PROPERTY_NOT_FOUND);
            o.description("property not found");
        }
    }

    public void onPropertyChanged(PropertyOperation o) {
        PropertyImage<?> p = (PropertyImage<?>) this.properties().get(o.pid().piid());
        if (p != null) {
            p.onPropertiesChanged(o);
        } else {
            o.status(Status.PROPERTY_NOT_FOUND);
            o.description("property not found");
        }
    }
}