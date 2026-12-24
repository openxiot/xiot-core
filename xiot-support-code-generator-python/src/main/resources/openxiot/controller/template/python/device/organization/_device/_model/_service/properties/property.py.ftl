from typing import Optional, Dict

from xiot_core.spec.typedef.definition.property.access import Access
from xiot_core.spec.typedef.definition.property.data.data_format import DataFormat
<#if dataFormat == "COMBINATION">
from xiot_core.spec.typedef.definition.property.data.value.vcombination import Vcombination
</#if>
from xiot_core.spec.typedef.definition.property.value_range import ValueRange
from xiot_core.spec.typedef.definition.property.value_list import ValueList
from xiot_core.spec.typedef.definition.property.value_definition import ValueDefinition
from xiot_core.spec.typedef.definition.urn.property_type import PropertyType
from xiot_core.support.typedef.controller.property_controller import PropertyController

<#if dataFormat == "COMBINATION">
    <#list memberProperties as memberProperty>
from .${memberProperty.fileName()} import ${memberProperty.className()}
    </#list>
</#if>

<#if dataFormat == "COMBINATION">
class ${className}Value:
    <#list memberProperties as memberProperty>
    ${memberProperty.instanceName()}: ${memberProperty.className()} = ${memberProperty.className()}()
    </#list>

    def __init__(self, value: Optional[Dict[int, object]]) -> None:
        if value is not None:
    <#list memberProperties as memberProperty>
            self.${memberProperty.instanceName()}.put_value(value[${memberProperty.className()}.IID])
    </#list>
        return

    def to_map(self) -> Dict[int, object]:
        _map: Dict[int, object] = {
    <#list memberProperties as memberProperty>
        <#if memberProperty.dataFormat() == "COMBINATION">
            ${memberProperty.className()}.IID: self.${memberProperty.instanceName()}.to_map(self.${memberProperty.instanceName()}.get_value()),
        <#else>
            ${memberProperty.className()}.IID: self.${memberProperty.instanceName()}.get_value(),
        </#if>
    </#list>
        }
        return _map
</#if>

# ${comment}
<#if dataFormat == "COMBINATION">
class ${className}(PropertyController[${className}Value]):
<#else>
class ${className}(PropertyController[${pythonFormat}]):
</#if>
    IID: int = ${iid}
    TYPE: str = "${propertyType}"

    def __init__(self):
        super().__init__(
            iid = self.IID,
            type_ = PropertyType(string = self.TYPE),
            access = Access(readable=${readable}, writable=${accessWritable}, notifiable=${notifiable}, argument=${argument}, scene=${scene}, timed_write=${timedWrite}),
            fmt = DataFormat.${dataFormat}
        )
<#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
</#list>

<#if constraintType == "value-range">
    <#if constraintValue??>
        <#-- 变量存在且不为 null -->
        self.constraint_value = ValueRange(DataFormat.${dataFormat},
            min_ = ${constraintValue.minValue().rawValue()},
            max_ = ${constraintValue.maxValue().rawValue()},
            step_ = <#if constraintValue.stepValue() ??>${constraintValue.stepValue().rawValue()}<#else>1</#if>
        )
    <#else>
        <#-- 变量不存在或为 null -->
        ### constraintValue is null
    </#if>
<#elseif constraintType == "value-list">
        value_list: list[ValueDefinition[${pythonFormat}]] = []
    <#list constraintValue.values() as item >
        desc_${item?index}: Dict[str, str] = {
        <#list item.description() as k, v>
            "${k}": "${v}",
        </#list>
        }
        value_list.append(ValueDefinition(fmt = DataFormat.${dataFormat}, raw_value = ${valueListLiterals[item?index]}, description = desc_${item?index}))

    </#list>
        self.constraint_value = ValueList(value_list)
        <#elseif constraintType == "length">
        self.constraint_value = Length(${constraintValue.minLength()}, ${constraintValue.maxLength()}))
        </#if>

        <#if hasDefaultValue == "true">
        self.defaultValue = ${defaultValue}
        </#if>

<#if dataFormat == "COMBINATION">
    def to_map(self, value: Optional[${className}Value]) -> Dict[int, object]:
        if value is not None:
            return value.to_map()
        return {}
</#if>
