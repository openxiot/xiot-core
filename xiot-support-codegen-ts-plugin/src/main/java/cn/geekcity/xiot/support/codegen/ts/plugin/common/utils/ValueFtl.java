package cn.geekcity.xiot.support.codegen.ts.plugin.common.utils;

import cn.geekcity.xiot.spec.definition.property.ValueDefinition;

public class ValueFtl {

    private final ValueDefinition<?> definition;

    public ValueFtl(ValueDefinition<?> definition) {
        this.definition = definition;
    }

    public String name() {
        return "v_" + definition.description()
                .replace(" ", "_")
                .replace("-", "_")
                .replace(".", "_")
                .toLowerCase();
    }

    public String value() {
        return definition.value().rawValue().toString();
    }
}
