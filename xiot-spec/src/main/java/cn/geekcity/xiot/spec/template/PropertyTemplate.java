package cn.geekcity.xiot.spec.template;

import cn.geekcity.xiot.spec.instance.Property;

/**
 * @author ouyang
 */
public class PropertyTemplate<T> extends Property<T> {

    private boolean required;

    public PropertyTemplate() {
    }

    public PropertyTemplate(Property<T> property) {
        this.iid(property.iid());
        this.type(property.type());
        this.description(property.description());
        this.format(property.format());
        this.access(property.access());
        this.constraintValue(property.constraintValue());
        this.unit(property.unit());
        this.members(property.members());
    }

    public PropertyTemplate(boolean required, Property<T> property) {
        this.required = required;
        this.iid(property.iid());
        this.type(property.type());
        this.description(property.description());
        this.format(property.format());
        this.access(property.access());
        this.constraintValue(property.constraintValue());
        this.unit(property.unit());
        this.members(property.members());
    }

    public boolean required() {
        return required;
    }

    public void required(boolean required) {
        this.required = required;
    }

    public boolean optional() {
        return ! required;
    }

    public void optional(boolean optional) {
        this.required = !optional;
    }
}