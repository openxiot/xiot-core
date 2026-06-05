from typing import Optional, Callable

from xiot_core.spec.typedef.definition.urn.event_type import EventType
from xiot_core.spec.typedef.operation.argument_operation import ArgumentOperation
from xiot_core.spec.typedef.operation.event_operation import EventOperation
from xiot_core.support.typedef.controller.event_controller import EventController

<#list arguments as s>
from ..properties.${s.fileName()} import ${s.className()}
    <#if s.combination()>
from ..properties.${s.fileName()} import ${s.className()}Value
    </#if>
</#list>

# ${comment}
class ${className}(EventController):
    IID: int = ${iid}
    TYPE: str = "${eventType}"

    def __init__(self):
        super().__init__(self.IID, EventType(string = self.TYPE))

        <#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
        </#list>

        self._observer: ${observer} | None = None

    def handle_event_occurred(self, o: EventOperation) -> None:
        if self._observer is not None:
<#list arguments as s>
    <#if s.dataFormat() == "COMBINATION">
        <#if s.list()>
            ${s.instanceName()}s: list[${s.className()}Value]  = self.__${s.instanceName()}s(o)
        <#else>
            ${s.instanceName()} = self.__${s.instanceName()}(o)
        </#if>
    <#else>
        <#if s.list()>
            ${s.instanceName()}s: list[${s.pythonFormat()}] = self.__${s.instanceName()}s(o)
        <#else>
            ${s.instanceName()} = self.__${s.instanceName()}(o)
        </#if>
    </#if>
</#list>
            self._observer(${argumentsInForEvent})

    def observer(self, observer: ${observer}) -> None:
        self._observer = observer

    <#list arguments as s>
    <#if s.dataFormat() == "COMBINATION">
    <#if s.list()>
    @staticmethod
    def __${s.instanceName()}s(o: EventOperation) -> list[${s.className()}Value]:
        argument: ArgumentOperation = o.arguments[${s.className()}.IID]
        if argument is None:
            raise ValueError("argument not found: " + str(${s.className()}.IID))

        objects: list[object] = argument.values
        if len(objects) == 0:
            raise ValueError("argument values is empty: " + str(${s.className()}.IID))

        values: list[${s.className()}Value] = []
        for item in objects:
            if isinstance(item, dict):
                values.append(${s.className()}Value(item))
            else:
                _LOGGER.error("argument value invalid: %s", type(item).__name__)

        return values
    <#else>
    @staticmethod
    <#if s.optional()>
    def __${s.instanceName()}(o: EventOperation) -> Optional[${s.className()}Value]:
    <#else>
    def __${s.instanceName()}(o: EventOperation) -> ${s.className()}Value:
    </#if>
        argument: ArgumentOperation = o.arguments[${s.className()}.IID]
        if argument is None:
            <#if s.optional()>
            return None
            <#else>
            raise ValueError("argument not found: " + str(${s.className()}.IID))
            </#if>

        objects: list[object] = argument.values
        if len(objects) == 0:
            raise ValueError("argument values is empty: " + str(${s.className()}.IID))

        # max: 1
        if len(objects) > 1:
            raise ValueError("argument values.size > 1: " + str(${s.className()}.IID))

        value: object = objects[0]
        if (! (value instanceof Map):
            raise ValueError("argument value invalid: " + value.getClass().getName())

        return new ${s.className()}Value((Dict<int, Object>)value)
    </#if>
    <#else>
    <#if s.list()>
    @staticmethod
    def __${s.instanceName()}s(o: EventOperation) -> list[${s.pythonFormat()}]:
        argument: Optional[ArgumentOperation] = o.arguments[${s.className()}.IID]
        if argument is None:
            raise ValueError("argument not found: " + str(${s.className()}.IID))

        objects: list[object] = argument.values
        if len(objects) == 0:
            raise ValueError("argument values is empty: " + str(${s.className()}.IID))

        values: list[${s.pythonFormat()}] = []

        for o in objects:
            if isinstance(o, ${s.pythonFormat()}):
                values.append(${s.pythonFormat()}(o))
            else:
                _LOGGER.error("argument value invalid: %", type(o).__name__)

        return values
    <#else>
    @staticmethod
    <#if s.optional()>
    def __${s.instanceName()}(o: EventOperation) -> Optional[${s.pythonFormat()}] :
    <#else>
    def __${s.instanceName()}(o: EventOperation) -> ${s.pythonFormat()} :
    </#if>
        argument: ArgumentOperation = o.arguments[${s.className()}.IID]
        if argument is None:
        <#if s.optional()>
            return None
        <#else>
            raise ValueError("argument not found: " + str(${s.className()}.IID))
        </#if>

        objects: list[object] = argument.values
        if len(objects) == 0:
            raise ValueError("argument values is empty: " + str(${s.className()}.IID))

        # max: 1
        if len(objects) > 1:
            raise ValueError("argument values.size > 1: " + str(${s.className()}.IID))

        value: object = objects[0]
        if not isinstance(value, ${s.pythonFormat()}):
            raise TypeError(f"Expected int, got {type(value).__name__}")

        return value
    </#if>
    </#if>

    </#list>