package cn.geekcity.xiot.support.codegen.vertx.typedef.controlled;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.intent.OperationIntentType;
import cn.geekcity.xiot.spec.operation.*;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.xid.EventID;
import cn.geekcity.xiot.spec.xid.PropertyID;
import cn.geekcity.xiot.utils.future.FutureMerger;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DeviceControlled extends DeviceInstance {

    private static final String TAG = DeviceControlled.class.getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);
    private String did;
    private Summary summary;

    public DeviceControlled(Urn type) {
        super(type);
    }

    public DeviceControlled(Urn type, Map<String, String> description, List<ServiceControlled> services) {
        super(type, description, null);

        for (ServiceControlled service : services) {
            for (Property<?> property : service.properties().values()) {
                if (property instanceof PropertyControlled<?>) {
                    PropertyControlled<?> p = (PropertyControlled<?>) property;
                    p.did = this::did;
                    p.siid = service::iid;
                }
            }

            this.services().put(service.iid(), service);
        }
    }

    public String did() {
        return did;
    }

    public Summary summary() {
        return summary;
    }

    public DeviceControlled did(String did) {
        this.did = did;
        return this;
    }

    public DeviceControlled summary(Summary summary) {
        this.summary = summary;
        return this;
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
        for (Service service : this.services().values()) {
            if (service instanceof ServiceControlled) {
                ((ServiceControlled) service).setOperator(_getter, _setter, _invoker);
            }
        }
    }

//    public Future<List<PropertyOperation>> getReadableProperties() {
//        List<Future<List<PropertyOperation>>> futures = new ArrayList<>();
//
//        for (Service service : this.services().values()) {
//            if (service instanceof ServiceControlled) {
//                futures.add(((ServiceControlled) service).getReadableProperties(did));
//            }
//        }
//
//        return FutureMerger.mergeList(futures);
//    }

    /**
     * 从DeviceControlled缓存数据中读取可读属性（设备影子），需要注意：DeviceControlled需要hold住属性值。
     * @return shadows
     */
    public List<Shadow> getShadow() {
        List<Shadow> list = new ArrayList<>();

        for (Service service : services().values()) {
            if (service instanceof ServiceControlled) {
                ServiceControlled s = (ServiceControlled) service;
                for (Property<?> property : s.properties().values()) {
                    PropertyControlled<?> p = (PropertyControlled<?>) property;
                    if (p.readable()) {
                        list.add(new Shadow(did, s.iid(), p.iid(), p.currentValue().rawValue()));
                    }
                }
            }
        }

        return list;
    }

    public <T extends AbstractOperation> Future<OperationIntent<T>> execute(OperationIntent<T> intent) {
        Promise<OperationIntent<T>> promise = Promise.promise();

        if (intent.did().equals(did)) {
            List<Future<T>> futures = intent.operations().stream()
                    .map(x -> execute(intent.type(), x))
                    .collect(Collectors.toList());

            FutureMerger.merge(futures)
                    .onComplete(ar -> {
                        if (ar.succeeded()) {
                            promise.complete(intent);
                        } else {
                            promise.fail(ar.cause());
                        }
                    });
        } else {
            logger.error("execute: " + intent.type() + " => did not matched: " + did + " != " + intent.did());
            intent.status(Status.DEVICE_ID_NOT_EXIST).description("did not matched");
            intent.operations().forEach(x -> x.status(Status.DEVICE_ID_NOT_EXIST).description("did not matched"));
            promise.complete(intent);
        }

        return promise.future();
    }

    public void addPropertyObserver(BiConsumer<PropertyID, Object> observer) {
        this.services().forEach((siid, service) -> {
            if (service instanceof ServiceControlled) {
                ((ServiceControlled) service).addPropertyObserver(observer);
            } else {
                throw new RuntimeException("service not instanceof ServiceControlled: " + service.getClass().getName());
            }
        });
    }

    public void addEventObserver(BiConsumer<EventID, Collection<ArgumentOperation>> observer) {
        this.services().forEach((siid, service) -> {
            if (service instanceof ServiceControlled) {
                ((ServiceControlled) service).addEventObserver(observer);
            } else {
                throw new RuntimeException("service not instanceof ServiceControlled: " + service.getClass().getName());
            }
        });
    }

    @SuppressWarnings("unchecked")
    private <T extends AbstractOperation> Future<T> execute(OperationIntentType type, T operation) {
        Promise<T> promise = Promise.promise();

        switch (type) {
            case GET_PROPERTIES:
                get((PropertyOperation)operation)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete((T) ar.result());
                            } else {
                                promise.fail(ar.cause());
                            }
                        });
                break;

            case SET_PROPERTIES:
                set((PropertyOperation)operation)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete((T) ar.result());
                            } else {
                                promise.fail(ar.cause());
                            }
                        });
                break;

            case INVOKE_ACTIONS:
                invoke((ActionOperation) operation)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete((T) ar.result());
                            } else {
                                promise.fail(ar.cause());
                            }
                        });
                break;

            default:
                throw new IllegalStateException("Unexpected value: " + type);
        }

        return promise.future();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        return type().equals(((DeviceControlled) o).type());
    }

    @Override
    public int hashCode() {
        return type().hashCode();
    }

    private Future<PropertyOperation> get(PropertyOperation property) {
        Service service = services().get(property.siid());
        if (service != null) {
            if (service instanceof ServiceControlled) {
                return ((ServiceControlled) service).get(property);
            } else {
                property.status(Status.INTERNAL_ERROR).description(TAG + "service not ServiceControlled");
            }
        } else {
            property.status(Status.SERVICE_NOT_FOUND).description(TAG + ": service not found");
        }

        return Future.succeededFuture(property);
    }

    private Future<PropertyOperation> set(PropertyOperation property) {
        Service service = services().get(property.siid());
        if (service != null) {
            if (service instanceof ServiceControlled) {
                return ((ServiceControlled) service).set(property);
            } else {
                property.status(Status.INTERNAL_ERROR).description(TAG + "service not ServiceControlled");
            }
        } else {
            property.status(Status.SERVICE_NOT_FOUND).description(TAG + ": service not found");
        }

        return Future.succeededFuture(property);
    }

    private Future<ActionOperation> invoke(ActionOperation action) {
        Service service = services().get(action.siid());
        if (service != null) {
            if (service instanceof ServiceControlled) {
                try {
                    return ((ServiceControlled) service).invoke(action);
                } catch (IotError e) {
                    action.status(e.status()).description(e.description());
                }
            } else {
                action.status(Status.INTERNAL_ERROR).description(TAG + "service not ServiceControlled");
            }
        } else {
            action.status(Status.SERVICE_NOT_FOUND).description(TAG + ": service not found");
        }

        return Future.succeededFuture(action);
    }

    public void update(Collection<Shadow> shadows) {
        for (Shadow shadow : shadows) {
            Service s = services().get(shadow.siid());
            if (s != null) {
                Property<?> p = s.properties().get(shadow.piid());
                if (p != null) {
                    p.setValue(shadow.value());
                }
            }
        }
    }

    public void onPropertyChanged(PropertyOperation property) {
        Service s = services().get(property.siid());
        if (s != null) {
            Property<?> found = s.properties().get(property.iid());
            if (found != null) {
                if (found instanceof PropertyControlled) {
                    PropertyControlled<?> p = (PropertyControlled<?>) found;
                    p.doChangeValue(property.value());
                }
            }
        }
    }

    public void onEventOccurred(EventOperation event) {
        Service s = services().get(event.siid());
        if (s != null) {
            Event found = s.events().get(event.iid());
            if (found != null) {
                if (found instanceof EventControlled) {
                    EventControlled e = (EventControlled) found;
                    e.doOccurred(event);
                }
            }
        }
    }
}