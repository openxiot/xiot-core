package ${packageName};

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Supplier;
<#if settable>
import java.util.function.Function;
</#if>

import cn.geekcity.xiot.spec.definition.property.*;

<#if dataFormat == "COMBINATION">
<#list memberProperties as memberProperty>
import ${packageName}.${memberProperty.className()};
</#list>
import cn.geekcity.xiot.spec.definition.property.data.value.Vcombination;
</#if>

import cn.geekcity.xiot.spec.definition.property.Access;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.xid.PropertyID;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.PropertyControlled;

import io.vertx.core.Future;


/**
 * Property: ${comment}
 */
<#if dataFormat == "COMBINATION">
public class ${className} extends PropertyControlled<${className}.Value> {
<#else>
public class ${className} extends PropertyControlled<${javaFormat}> {
</#if>

    public static final int IID = ${iid};
    public static final String TYPE = "${propertyType}";

    public ${className}(Supplier<String> did, Supplier<Integer> siid) {
        this();
        this.did = did;
        this.siid = siid;
    }

    public ${className}() {
        super(IID, new PropertyType(TYPE), new Access(${accessWritable}, ${readable}, ${notifiable}, ${argument}, ${scene}, ${timedWrite}), DataFormat.${dataFormat});

        <#list descriptions as d>
        super.description().put("${d.name()}", "${d.value()}");
        </#list>

        <#if constraintType == "value-range">
        super.constraintValue(new ValueRange<>(DataFormat.${dataFormat}, ${constraintValue.minValue().rawValue()}, ${constraintValue.maxValue().rawValue()}<#if (dataFormat == "UINT32" || dataFormat == "BITMAP32") && constraintValue.maxValue().rawValue()?is_number && constraintValue.maxValue().rawValue()?long gt 2147483647>L</#if>, ${constraintValue.stepValue().rawValue()}));
        <#elseif constraintType == "value-list">
        List<ValueDefinition<${javaFormat}>> valueList = new ArrayList<>();
        <#list constraintValue.values() as item >
        Map<String, String> _map${item?index} = new HashMap<>();
        <#list item.description() as k, v>
        _map${item?index}.put("${k}", "${v}");
        </#list>
        valueList.add(new ValueDefinition<>(DataFormat.${dataFormat}, ${item.value()}, _map${item?index}));

        </#list>
        super.constraintValue(new ValueList<>(valueList));
        <#elseif constraintType == "length">
        super.constraintValue(new Length<>(${constraintValue.minLength()}, ${constraintValue.maxLength()}));
        </#if>
    }

    <#if gettable>
    <#if dataFormat == "COMBINATION">
    public ${className} doGet(Supplier<Future<${className}.Value>> getter) {
    <#else>
    public ${className} doGet(Supplier<Future<${javaFormat}>> getter) {
    </#if>
        this.getter = getter;
        return this;
    }
    </#if>

    <#if settable>
    <#if dataFormat == "COMBINATION">
    public ${className} doSet(Function<${className}.Value, Future<Void>> setter) {
    <#else>
    public ${className} doSet(Function<${javaFormat}, Future<Void>> setter) {
    </#if>
        this.setter = setter;
        return this;
    }
    </#if>

    <#if dataFormat == "COMBINATION">
    public static class Value {
        <#list memberProperties as memberProperty>
        public ${memberProperty.className()} ${memberProperty.instanceName()} = new ${memberProperty.className()}();
        </#list>

        public Value() {
        }

        public Value(Map<Integer, Object> value) {
            try {
                <#list memberProperties as memberProperty>
                ${memberProperty.instanceName()}.putValue(value.get(${memberProperty.className()}.IID));
                </#list>
            } catch (IotError e) {
                e.printStackTrace();
            }
        }

        public Map<Integer, Object> toMap() {
            Map<Integer, Object> map = new HashMap<>();
            <#list memberProperties as memberProperty>
                <#if memberProperty.dataFormat() == "COMBINATION">
            map.put(${memberProperty.className()}.IID, ${memberProperty.instanceName()}.toMap(${memberProperty.instanceName()}.getValue()));
                <#else>
            map.put(${memberProperty.className()}.IID, ${memberProperty.instanceName()}.getValue());
                </#if>
            </#list>
            return map;
        }
    }

    @Override
    protected ${className}.Value valueOf(Map<Integer, Object> value) {
        return new Value(value);
    }

    @Override
    protected Map<Integer, Object> toMap(${className}.Value value) {
        return value.toMap();
    }
    </#if>
}
