package cn.geekcity.xiot.spec.rule.execute.autoscaling;

import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.PropertyID;

public class Autoscaling {

    private Context sink;
    private Context source;

    public Autoscaling(Context source, Context sink) {
        this.source = source;
        this.sink = sink;
    }

    public Context sink() {
        return sink;
    }

    public void sink(Context sink) {
        this.sink = sink;
    }

    public Context source() {
        return source;
    }

    public void source(Context source) {
        this.source = source;
    }

    public void compute() throws IotError {
        Property<?> propertySource = this.source.property();
        if (propertySource.constraintValue() == null) {
            throw new IotError(Status.PROPERTY_VALUE_ERROR, "触发属性的取值没有约束值");
        }

        if (! (propertySource.constraintValue() instanceof ValueRange<?>)) {
            throw new IotError(Status.PROPERTY_VALUE_ERROR, "触发属性的取值约束不是ValueRange");
        }

        Property<?> propertySink = this.sink.property();
        if (propertySink.constraintValue() == null) {
            throw new IotError(Status.PROPERTY_VALUE_ERROR, "执行属性的取值没有约束值");
        }

        if (! (propertySink.constraintValue() instanceof ValueRange<?>)) {
            throw new IotError(Status.PROPERTY_VALUE_ERROR, "执行属性的取值约束不是ValueRange");
        }

        // (a, b) -> (x, y);
        ValueRange<?> sourceValue = (ValueRange<?>) propertySource.constraintValue();
        Object a = sourceValue.minValue().rawValue();
        Object b = sourceValue.maxValue().rawValue();

        ValueRange<?> sinkValue = (ValueRange<?>) propertySink.constraintValue();
        Object x = sinkValue.minValue().rawValue();
        Object y = sinkValue.maxValue().rawValue();

        switch (propertySink.format()) {
            case UINT8:
            case UINT16:
            case UINT32:
            case INT8:
            case INT16:
            case INT32:
            case INT64:
                sink.value(getAutoscalingIntegerValue(a, b, x, y, source.value()));
                break;

            case FLOAT:
                sink.value(getAutoscalingFloatValue(a, b, x, y, source.value()));
                break;

            default:
                throw new IotError(Status.PROPERTY_VALUE_ERROR, "执行属性的格式不是数值类型！");
        }
    }

    private int getAutoscalingIntegerValue(Object a, Object b, Object x, Object y, Object v) {
        double value = getAutoscalingValue(a, b, x, y, v);
        return (int) value;
    }

    private float getAutoscalingFloatValue(Object a, Object b, Object x, Object y, Object v) {
        double value = getAutoscalingValue(a, b, x, y, v);
        return (float) value;
    }

    private double getAutoscalingValue(Object a0, Object b0, Object x0, Object y0, Object v0) {
        double a = Double.parseDouble(a0.toString());
        double b = Double.parseDouble(b0.toString());
        double x = Double.parseDouble(x0.toString());
        double y = Double.parseDouble(y0.toString());
        double v = Double.parseDouble(v0.toString());
        return x + (y - x) / (b - a) * v;
    }

    public static class Context {

        private Device device;
        private DeviceImage image;
        private PropertyID pid;
        private Object value;

        public Context(Device device, PropertyID pid) {
            this.device = device;
            this.pid = pid;
        }

        public Context(Device device, PropertyID pid, Object value) {
            this.device = device;
            this.pid = pid;
            this.value = value;
        }

        public Device device() {
            return device;
        }

        public void device(Device device) {
            this.device = device;
        }

        public DeviceImage image() {
            return image;
        }

        public void image(DeviceImage image) {
            this.image = image;
        }

        public PropertyID pid() {
            return pid;
        }

        public void pid(PropertyID pid) {
            this.pid = pid;
        }

        public Object value() {
            return value;
        }

        public void value(Object value) {
            this.value = value;
        }

        public Property<?> property() {
            Service service = image.services().get(pid.siid());
            if (service == null) {
                return null;
            }

            return service.properties().get(pid.iid());
        }
    }
}
