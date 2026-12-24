import {
    Access,
    DataFormat,
    Property,
    PropertyController,
    PropertyType,
    ValueDefinition,
    ValueList,
    ValueRange
} from "@openxiot/xiot-core-spec-ts";

<#if dataFormat == "COMBINATION">
<#list memberProperties as memberProperty>
import {${memberProperty.className()}} from "./${memberProperty.className()}";
</#list>
</#if>

/**
 * Property: ${comment}
 */
<#if dataFormat == "COMBINATION">
export class ${className}Value {

<#list memberProperties as memberProperty>
    public ${memberProperty.instanceName()}: ${memberProperty.className()} = new ${memberProperty.className()}();
</#list>

    public static of(value: Map<number, any>): ${className}Value {
        const thiz = new ${className}Value();
        <#list memberProperties as memberProperty>
        const _value${memberProperty.iid()} = value.get(${memberProperty.className()}.IID);
        if (_value${memberProperty.iid()} !== undefined && _value${memberProperty.iid()} !== null) {
            thiz.${memberProperty.instanceName()}.putValue(_value${memberProperty.iid()});
        }
        </#list>
        return thiz;
    }

    public toMap(): Map<number, any> {
        const map = new Map<number, any>();
        <#list memberProperties as memberProperty>
        map.set(${memberProperty.className()}.IID, this.${memberProperty.instanceName()}.getValue());
        </#list>
        return map;
    }
}

</#if>
export class ${className} extends PropertyController {

    public static IID: number = ${iid};
    public static TYPE: string = "${propertyType}";

    public constructor() {
        super(new Property(
            ${className}.IID,
            new PropertyType(${className}.TYPE),
            new Map<string, string>(),
            DataFormat.${dataFormat},
            Access.of(${readable}, ${accessWritable}, ${notifiable}, ${argument}, ${scene}, ${timedWrite})
        ));

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>

        <#if constraintType == "value-range">
        this.constraintValue = new ValueRange(DataFormat.${dataFormat}, [${constraintValue.minValue().rawValue()}, ${constraintValue.maxValue().rawValue()}<#if constraintValue.stepValue()??>, ${constraintValue.stepValue().rawValue()}</#if>]);
        <#elseif constraintType == "value-list">
        const list: ValueList = new ValueList();
        <#list constraintValue.values() as item>
        const _map${item?index}: Map<string, string> = new Map<string, string>();
        <#list item.description() as k, v>
        _map${item?index}.set("${k}", "${v}");
        </#list>
        list.values.push(new ValueDefinition(DataFormat.${dataFormat}, <#if dataFormat == "STRING" || dataFormat == "HEX" || dataFormat == "TLV8">"${item.value()}"<#else>${item.value()}</#if>, _map${item?index}));
        </#list>
        this.constraintValue = list;
        </#if>

        <#if hasDefaultValue == "true">
        this.setDefaultValue(${defaultValue});
        </#if>

        <#if dataFormat == "COMBINATION">
        <#list memberProperties as memberProperty>
        this.members.push(${memberProperty.className()}.IID);
        </#list>
        </#if>
    }

    <#if dataFormat == "COMBINATION">
    public valueOf(value: Map<number, any>): any | null {
        return ${className}Value.of(value);
    }

    public toMap(value: ${className}Value): Map<number, any> {
        return value.toMap();
    }
    </#if>
}
