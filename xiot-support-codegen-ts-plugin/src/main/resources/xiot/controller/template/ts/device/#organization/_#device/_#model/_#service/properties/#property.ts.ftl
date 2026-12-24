
<#--import cn.geekcity.xiot.spec.definition.property.*;-->
<#--import cn.geekcity.xiot.spec.definition.property.data.DataFormat;-->
<#--import cn.geekcity.xiot.spec.definition.urn.PropertyType;-->
<#--import cn.geekcity.xiot.spec.error.IotError;-->

import {Property, ValueRange, ValueList, ValueDefinition, PropertyController} from "@gkct/xiot-core-spec-ts";
import {PropertyType} from "@gkct/xiot-core-spec-ts/dist/xiot/core/spec/typedef/definition/urn/PropertyType";
import {DataFormat} from "@gkct/xiot-core-spec-ts/dist/xiot/core/spec/typedef/definition/property/data/DataFormat";
import {Access} from "@gkct/xiot-core-spec-ts/dist/xiot/core/spec/typedef/definition/property/Access";

<#if dataFormat == "COMBINATION">
<#list memberProperties as memberProperty>
import {${memberProperty.className()}} from "./${memberProperty.className()}";
</#list>
<#--import cn.geekcity.xiot.spec.definition.property.data.value.Vcombination;-->
</#if>

<#if dataFormat == "COMBINATION">
export class ${className}Value {
<#list memberProperties as memberProperty>
    public ${memberProperty.instanceName()}: ${memberProperty.className()} = new ${memberProperty.className()}();
</#list>

    public constructor() {
    }

    public static of(value: any): ${className}Value {
        const thiz = new ${className}Value();
        <#list memberProperties as memberProperty>
        thiz.${memberProperty.instanceName()}.putValue(value[${memberProperty.className()}.IID]);
        </#list>
        return thiz;
    }

    public toMap(): Map<number, any> {
        const map = new Map<number, any>;
        <#list memberProperties as memberProperty>
        map.set(${memberProperty.className()}.IID, this.${memberProperty.instanceName()}.getValue());
        </#list>
        return map;
    }
}
</#if>

/**
 * Property: ${comment}
 */
export class ${className} extends PropertyController {

    public static IID = ${iid};
    public static TYPE = "${propertyType}";

    public constructor() {
        super(new Property(${className}.IID, new PropertyType(${className}.TYPE), new Map<string, string>(), DataFormat.${dataFormat}, Access.of(${readable}, ${accessWritable}, ${notifiable}, ${argument}, ${scene}, ${timedWrite})));

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>

        <#if constraintType == "value-range">
        this.constraintValue = new ValueRange(DataFormat.${dataFormat}, [${constraintValue.minValue().rawValue()}, ${constraintValue.maxValue().rawValue()}<#if dataFormat == "UINT32" && constraintValue.maxValue().rawValue()?is_number && constraintValue.maxValue().rawValue()?long gt 2147483647></#if>, ${constraintValue.stepValue().rawValue()}]);
        <#elseif constraintType == "value-list">
        const list: ValueList = new ValueList();
            <#list constraintValue.values() as item >
        const _map${item?index} = new Map();
            <#list item.description() as k, v>
        _map${item?index}.set("${k}", "${v}");
            </#list>
        list.values.push(new ValueDefinition(DataFormat.${dataFormat}, ${item.value()}, _map${item?index}));

            </#list>
        this.constraintValue = list;
        <#elseif constraintType == "length">
        super.constraintValue(new Length<>(${constraintValue.minLength()}, ${constraintValue.maxLength()}));
        </#if>

        <#if hasDefaultValue == "true">
        super.defaultValue(${defaultValue});
        </#if>

        <#if dataFormat == "COMBINATION">
            <#list memberProperties as memberProperty>
        this.members.push(${memberProperty.className()}.IID);
            </#list>
        </#if>
    }

    <#if dataFormat == "COMBINATION">
    override valueOf(value: Map<number, any>): any | null {
        return ${className}Value.of(value);
    }

    override toMap(value: ${className}Value): Map<number, any> {
        return value.toMap();
    }
    </#if>
}