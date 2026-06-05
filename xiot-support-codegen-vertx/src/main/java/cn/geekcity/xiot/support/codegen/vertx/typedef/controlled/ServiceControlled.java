package cn.geekcity.xiot.support.codegen.vertx.typedef.controlled;

import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.EventID;
import cn.geekcity.xiot.spec.xid.PropertyID;
import cn.geekcity.xiot.utils.future.FutureMerger;
import io.vertx.core.Future;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class ServiceControlled extends Service {

    private static final String TAG = ServiceControlled.class.getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);

    public ServiceControlled(int iid, ServiceType type) {
        super(iid, type);
    }

    public ServiceControlled(
            int iid,
            ServiceType type,
            Map<String, String> description,
            List<Property<Object>> properties,
            List<Action> actions,
            List<Event> events
    ) {
        super(iid, type, description, properties, actions, events);
    }

    /**
     * 设备抽象类使用的通用操作，用来做透传，主要是网关使用。
     * @param _getter property getter
     * @param _setter property setter
     * @param _invoker action invoker
     */
    public void setOperator(
            Function<PropertyOperation, Future<PropertyOperation>> _getter,
            Function<PropertyOperation, Future<PropertyOperation>> _setter,
            Function<ActionOperation, Future<ActionOperation>> _invoker
    ) {
        for (Property<?> property : properties().values()) {
            if (property instanceof PropertyControlled) {
                PropertyControlled<?> p = (PropertyControlled<?>) property;
                p.setOperator(_getter, _setter);
            }
        }

        for (Action action : actions().values()) {
            if (action instanceof ActionControlled) {
                ActionControlled a = (ActionControlled) action;
                a.setOperator(_invoker);
            }
        }
    }

    public Future<List<PropertyOperation>> getReadableProperties(String did) {
        List<Future<PropertyOperation>> futures = new ArrayList<>();

        for (Property<?> property : properties().values()) {
            if (property instanceof PropertyControlled) {
                if (property.readable()) {
                    futures.add(((PropertyControlled<?>) property).get(new PropertyOperation(did, iid(), property.iid())));
                }
            }
        }

        return FutureMerger.merge(futures);
    }

    public Future<PropertyOperation> get(PropertyOperation operation) {
        logger.debug("get: " + operation.pid().toString());

        Property<?> property = properties().get(operation.iid());
        if (property != null) {
            if (property instanceof PropertyControlled) {
                return ((PropertyControlled<?>) property).get(operation);
            } else {
                operation.status(Status.INTERNAL_ERROR).description(TAG + ": property not PropertyControlled");
            }
        } else {
            operation.status(Status.PROPERTY_NOT_FOUND).description(TAG + ": property not found");
        }

        return Future.succeededFuture(operation);
    }

    public Future<PropertyOperation> set(PropertyOperation operation) {
        logger.debug("set: " + operation.pid().toString());

        Property<?> property = properties().get(operation.iid());
        if (property != null) {
            if (property instanceof PropertyControlled) {
                return ((PropertyControlled<?>) property).set(operation);
            } else {
                operation.status(Status.INTERNAL_ERROR).description(TAG + ": property not PropertyControlled");
            }
        } else {
            operation.status(Status.PROPERTY_NOT_FOUND).description(TAG + ": property not found");
        }

        return Future.succeededFuture(operation);
    }

    public Future<ActionOperation> invoke(ActionOperation operation) throws IotError {
        logger.debug("invoke: " + operation.toString());

        Action action = actions().get(operation.iid());
        if (action != null) {
            if (action instanceof ActionControlled) {
                return ((ActionControlled) action).invoke(operation);
            } else {
                operation.status(Status.INTERNAL_ERROR).description(TAG + ": action not ActionControlled");
            }
        } else {
            operation.status(Status.ACTION_NOT_FOUND).description(TAG + ": action not found");
        }

        return Future.succeededFuture(operation);
    }

    public void addPropertyObserver(BiConsumer<PropertyID, Object> observer) {
        properties().forEach((piid, property) -> {
            if (property instanceof PropertyControlled) {
                ((PropertyControlled<?>) property).observer(observer);
            } else {
                throw new RuntimeException("property not instanceof PropertyControlled: " + property.getClass().getName());
            }
        });
    }

    public void addEventObserver(BiConsumer<EventID, Collection<ArgumentOperation>> observer) {
        events().forEach((eiid, event) -> {
            if (event instanceof EventControlled) {
                ((EventControlled) event).observer(observer);
            } else {
                throw new RuntimeException("event not instanceof EventControlled: " + event.getClass().getName());
            }
        });
    }
}