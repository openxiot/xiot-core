package cn.geekcity.xiot.spec.definition.property.data;

public abstract class DataValue<T> {

    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        throw new RuntimeException("not implemented!");
    }

    public <E extends DataValue<?>> boolean validate(E min, E max) {
        throw new RuntimeException("not implemented!");
    }

    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        throw new RuntimeException("not implemented!");
    }

    public abstract T rawValue();
}