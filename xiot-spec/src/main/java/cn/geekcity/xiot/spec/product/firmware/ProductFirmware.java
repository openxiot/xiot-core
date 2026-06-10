package cn.geekcity.xiot.spec.product.firmware;

import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;

public class ProductFirmware {

    private String name;
    private String description;
    private Type type;
    private Creator creator;
    private Updater updater;

    public String name() {
        return name;
    }

    public ProductFirmware name(String name) {
        this.name = name;
        return this;
    }

    public String description() {
        return description;
    }

    public ProductFirmware description(String description) {
        this.description = description;
        return this;
    }

    public Type type() {
        return type;
    }

    public ProductFirmware type(Type type) {
        this.type = type;
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public ProductFirmware creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public ProductFirmware updater(Updater updater) {
        this.updater = updater;
        return this;
    }

    public enum Type {
        SIMPLE("simple"),
        COMBINATION("combination");

        private final String value;

        Type(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        public static Type of(String value) {
            for (Type type : Type.values()) {
                if (value.equals(type.value)) {
                    return type;
                }
            }

            return Type.SIMPLE;
        }
    }
}
