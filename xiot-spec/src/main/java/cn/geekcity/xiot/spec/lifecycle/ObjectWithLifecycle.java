package cn.geekcity.xiot.spec.lifecycle;

public class ObjectWithLifecycle<T> {

    private Lifecycle lifecycle;
    private T value;

    public ObjectWithLifecycle(Lifecycle lifecycle, T value) {
        this.lifecycle = lifecycle;
        this.value = value;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ObjectWithLifecycle<T> lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public T value() {
        return this.value;
    }

    public ObjectWithLifecycle<T> value(T object) {
        this.value = object;
        return this;
    }
}
