from typing import Optional, Callable, Dict

from xiot_core.spec.typedef.definition.urn.event_type import EventType
from xiot_core.spec.typedef.operation.argument_operation import ArgumentOperation
from xiot_core.spec.typedef.operation.event_operation import EventOperation
from xiot_core.support.typedef.controlled.event_controlled import EventControlled

<#list arguments as s>
from ..properties.${s.fileName()} import ${s.className()}
    <#if s.combination()>
from ..properties.${s.fileName()} import ${s.className()}Value
    </#if>
</#list>

# ${comment}
class ${className}(EventControlled):
    IID: int = ${iid}
    TYPE: str = "${eventType}"

    def __init__(self, siid: int):
        super().__init__(self.IID, EventType(string = self.TYPE))
        <#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
        </#list>
        self._siid = siid
        self._observer: ${observer} | None = None

    def observer(self, observer: ${observer}) -> None:
        self._observer = observer

<#if hasArguments>
    def trigger(self, device_id: str, ${argumentsInForDefinition}) -> None:
        if self._observer is not None:
            self._observer(self.__to_arguments(${argumentsInForCall}))
<#else>
    def trigger(self, device_id: str) -> None:
        if self._observer is not None:
            self._observer([])
</#if>

    <#if hasArguments>
    def __to_arguments(self, ${argumentsInForDefinition}) -> Dict[int, ArgumentOperation]:
        arguments: Dict[int, ArgumentOperation] = {}
        <#list arguments as s>
        <#if s.optional()>
        if ${s.instanceName()}<#if s.list()>s</#if> is not None:
        <#if s.list()>
            <#if s.hasMember()>
            arguments[${s.className()}.IID] = ArgumentOperation(piid=${s.className()}.IID, values=[v.to_map() for v in ${s.instanceName()}s])
            <#else>
            arguments[${s.className()}.IID] = ArgumentOperation(piid=${s.className()}.IID, values=${s.instanceName()}s)
            </#if>
        <#else>
            <#if s.hasMember()>
            arguments[${s.className()}.IID] = ArgumentOperation(piid=${s.className()}.IID, value=${s.instanceName()}.to_map())
            <#else>
            arguments[${s.className()}.IID] = ArgumentOperation(piid=${s.className()}.IID, value=${s.instanceName()})
            </#if>
        </#if>
        <#else>
        <#if s.list()>
            <#if s.hasMember()>
            arguments[${s.className()}.IID] = ArgumentOperation(piid=${s.className()}.IID, values=[v.to_map() for v in ${s.instanceName()}s])
            <#else>
            arguments[${s.className()}.IID] = ArgumentOperation(piid=${s.className()}.IID, values=${s.instanceName()}s)
            </#if>
        <#else>
            <#if s.hasMember()>
            arguments[${s.className()}.IID] = ArgumentOperation(piid=${s.className()}.IID, value=${s.instanceName()}.to_map())
            <#else>
            arguments[${s.className()}.IID] = ArgumentOperation(piid=${s.className()}.IID, value=${s.instanceName()})
            </#if>
        </#if>
        </#if>
        </#list>
        return arguments
    </#if>
