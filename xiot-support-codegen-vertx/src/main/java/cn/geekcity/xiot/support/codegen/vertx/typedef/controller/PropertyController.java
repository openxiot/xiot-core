package cn.geekcity.xiot.support.codegen.vertx.typedef.controller;

import cn.geekcity.xiot.spec.definition.property.Access;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.operator.PropertySetterWrapper;
import io.vertx.core.Future;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class PropertyController<T> extends Property<T> {

    private PropertySetterWrapper setter;
    private final Map<String, Consumer<T>> observers = new ConcurrentHashMap<>();

    public PropertyController() {
    }

    public PropertyController(int iid, PropertyType type, Access access, DataFormat format) {
        super(iid, type, null, access, format, null, null);
    }

    public PropertyController(Property<T> property) {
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

    public void addObserver(Consumer<T> observer) {
        this.observers.put(observer.toString(), observer);
    }

    public void removeObserver(Consumer<T> observer) {
        this.observers.remove(observer.toString());
    }

    public void handlePropertyChanged(PropertyOperation o) {
        super.setValueForOperation(o);

        if (o.isCompleted()) {
            observers.forEach((id, observer) -> observer.accept(getValue()));
        }
    }

    public void setter(PropertySetterWrapper setter) {
        this.setter = setter;
    }

    public Future<T> set(T value) {
        if (this.writable()) {
            if (setter != null) {
                if (format() == DataFormat.COMBINATION) {
                    return setter.call(iid(), toMap(value)).map(value);
                } else {
                    return setter.call(iid(), value).map(value);
                }
            } else {
                return Future.failedFuture("property set: cannot implemented");
            }
        }

        return Future.failedFuture("property cannot write");
    }

    public void set(T value, Consumer<T> success, Consumer<Throwable> error) {
        set(value)
                .onSuccess(success::accept)
                .onFailure(error::accept);
    }

//    @SuppressWarnings("unchecked")
//    public T get() {
//        if (format() == DataFormat.COMBINATION) {
//            if (currentValue().rawValue() instanceof Map<?, ?>) {
//                return valueOf((Map<Integer, Object>) currentValue().rawValue());
//            } else {
//                return null;
//            }
//        } else {
//            return currentValue().rawValue();
//        }
//    }

//    /**
//     * 构造组合属性值，由具体的组合属性实现，普通属性不需要实现。
//     */
//    protected T valueOf(Map<Integer, Object> value) {
//        return null;
//    }
//
//    protected Map<Integer, Object> toMap(T value) {
//        return new HashMap<>();
//    }
}
