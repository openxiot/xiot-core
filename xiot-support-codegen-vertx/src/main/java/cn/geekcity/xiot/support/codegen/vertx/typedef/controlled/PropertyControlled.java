package cn.geekcity.xiot.support.codegen.vertx.typedef.controlled;

import cn.geekcity.xiot.spec.definition.property.Access;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.intent.OperationIntentType;
import cn.geekcity.xiot.spec.operation.*;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.PropertyID;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class PropertyControlled<T> extends Property<T> {

    private static final String TAG = PropertyControlled.class.getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);
    private final Map<String, BiConsumer<PropertyID, Object>> observers = new HashMap<>();
    protected Supplier<Future<T>> getter;
    protected Function<T, Future<Void>> setter;
    protected Supplier<String> did;
    protected Supplier<Integer> siid;

    /**
     * 设备抽象类使用的通用读写操作，用来做透传，主要是网关使用。
     */
    private Function<PropertyOperation, Future<PropertyOperation>> _getter;
    private Function<PropertyOperation, Future<PropertyOperation>> _setter;

    public PropertyControlled() {
    }

    public PropertyControlled(int iid, PropertyType type, Access access, DataFormat format) {
        super(iid, type, null, access, format, null, null);
    }

    public PropertyControlled(Property<T> property) {
        this.iid(property.iid());
        this.type(property.type());
        this.description(property.description());
        this.format(property.format());
        this.access(property.access());
        this.constraintValue(property.constraintValue());
        this.unit(property.unit());
        this.members(property.members());
        super.initializeValue();
    }

    public void observer(BiConsumer<PropertyID, Object> observer) {
        this.observers.put(observer.toString(), observer);
    }

    /**
     * 设备抽象类使用的通用读写操作，用来做透传，主要是网关使用。
     * @param _getter property getter
     * @param _setter property setter
     */
    public void setOperator(
            Function<PropertyOperation, Future<PropertyOperation>> _getter,
            Function<PropertyOperation, Future<PropertyOperation>> _setter
    ) {
        this._getter = _getter;
        this._setter = _setter;
    }

    public Future<T> get() {
        if (getter != null) {
            return getter.get();
        } else {
            return Future.failedFuture("getter not found");
        }
    }

    public Future<Void> set(T value) {
        if (setter != null) {
            return setter.apply(value);
        } else {
            return Future.failedFuture("setter not found");
        }
    }

    public Future<PropertyOperation> get(PropertyOperation operation) {
        Promise<PropertyOperation> promise = Promise.promise();

        logger.debug("get: " + operation.pid().toString());

        if (readable()) {
            if (getter != null) {
                getter.get()
                        .onSuccess(v -> {
                            if (v == null) {
                                logger.warn("get property error: value is null");
                                promise.complete(operation.value(format().createDefaultValue().rawValue()));
                            } else {
                                if (format() == DataFormat.COMBINATION) {
                                    Map<Integer, Object> value = toMap(v);
                                    super.setValue(value);
                                    promise.complete(operation.value(value));
                                } else {
                                    super.setValue(v);
                                    promise.complete(operation.value(v));
                                }
                            }
                        })
                        .onFailure(t -> {
                            logger.error(t);
                            promise.complete(operation.error(Status.INTERNAL_ERROR, t.getMessage()));
                        });
            } else if (_getter != null) {
                return _getter.apply(operation);
            } else {
                operation.status(Status.INTERNAL_ERROR);
                operation.description("property getter is null");
                promise.complete(operation);
            }
        } else {
            operation.status(Status.PROPERTY_CANNOT_READ);
            operation.description("property cannot read");
            promise.complete(operation);
        }

        return promise.future();
    }

    @SuppressWarnings("unchecked")
    public Future<PropertyOperation> set(PropertyOperation property) {
        Promise<PropertyOperation> promise = Promise.promise();

        logger.debug("set: " + property.pid().toString());

        if (writable()) {
            if (setter != null) {
                try {
                    T value = (format() != DataFormat.COMBINATION) ? (T) property.value() : valueOf((Map<Integer, Object>)(property.value()));
                    setter.apply(value)
                            .onFailure(t -> promise.complete(property.error(Status.INTERNAL_ERROR, t.getMessage())))
                            .onSuccess(v -> {
                                promise.complete(property.error(Status.COMPLETED, null));
                                doChange(value);
                            });
                } catch (Exception e) {
                    property.status(Status.PROPERTY_VALUE_ERROR);
                    property.description("value: " + property.value() + ", format: " + property.value().getClass().getName());
                    promise.complete(property);
                }
            } else if (_setter != null) {
              return _setter.apply(property);
            } else {
                property.status(Status.INTERNAL_ERROR);
                property.description("property setter is null");
                promise.complete(property);
            }
        } else {
            property.status(Status.PROPERTY_CANNOT_WRITE);
            property.description("property cannot write");
            promise.complete(property);
        }

        return promise.future();
    }

    public void doChange(T v) {
        super.setValue(v);

        PropertyID pid = pid();

        if (format() == DataFormat.COMBINATION) {
            observers.forEach((id, observer) -> observer.accept(pid, toMap(v)));
        } else {
            observers.forEach((id, observer) -> observer.accept(pid, v));
        }
    }

    public void doChangeValue(Object value) {
        super.setValue(value);
        PropertyID pid = pid();
        observers.forEach((id, observer) -> observer.accept(pid, value));
    }

    private PropertyID pid() {
        return new PropertyID(did.get(), siid.get(), iid());
    }

    @SuppressWarnings("unchecked")
    private <X extends AbstractOperation> Future<X> execute(OperationIntentType type, X operation) {
        Promise<X> promise = Promise.promise();

        switch (type) {
            case GET_PROPERTIES:
                get((PropertyOperation)operation)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete((X) ar.result());
                            } else {
                                promise.fail(ar.cause());
                            }
                        });
                break;

            case SET_PROPERTIES:
                set((PropertyOperation)operation)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete((X) ar.result());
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
}