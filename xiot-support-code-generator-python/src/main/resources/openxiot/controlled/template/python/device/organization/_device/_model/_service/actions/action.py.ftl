from typing import Optional, Dict, Callable, Awaitable

from xiot_core.spec.typedef.definition.urn.action_type import ActionType
from xiot_core.spec.typedef.operation.argument_operation import ArgumentOperation
from xiot_core.spec.typedef.operation.action_operation import ActionOperation
from xiot_core.support.typedef.controlled.action_controlled import ActionControlled

<#list argumentsIn as s>
from ..properties.${s.fileName()} import ${s.className()}
    <#if s.combination()>
from ..properties.${s.fileName()} import ${s.className()}Value
    </#if>
</#list>

<#list argumentsOut as s>
from ..properties.${s.fileName()} import ${s.className()}
    <#if s.combination()>
from ..properties.${s.fileName()} import ${s.className()}Value
    </#if>
</#list>

import logging

_LOGGER = logging.getLogger(__name__)

# ${comment}
class ${className}(ActionControlled):
    IID: int = ${iid}
    TYPE: str = "${actionType}"

    def __init__(self):
        super().__init__(self.IID, ActionType(string = self.TYPE))
        <#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
        </#list>
        self._invocation: Optional[Callable[..., Awaitable]] = None

    def on_invoke(self, handler: Callable[..., Awaitable]) -> None:
        """Set the invocation handler for this action."""
        self._invocation = handler

    async def invoke(self, action: ActionOperation) -> ActionOperation:
        if self._invocation is None:
            _LOGGER.error("invocation handler not set for %s", self.TYPE)
            return action

        try:
    <#if hasArgumentsIn>
        <#list argumentsIn as s>
        <#if s.list()>
            <#if s.hasMember()>
            ${s.instanceName()}s: list[${s.className()}Value] = self.__${s.instanceName()}s(action)
            <#else>
            ${s.instanceName()}s: list[${s.pythonFormat()}] = self.__${s.instanceName()}s(action)
            </#if>
        <#else>
            <#if s.hasMember()>
            ${s.instanceName()}: Optional[${s.className()}Value] = self.__${s.instanceName()}(action)
            <#else>
            ${s.instanceName()}: Optional[${s.pythonFormat()}] = self.__${s.instanceName()}(action)
            </#if>
        </#if>
        </#list>

            await self._invocation(${argumentsInForCall})
    <#else>
            await self._invocation()
    </#if>
        except Exception as e:
            _LOGGER.exception("action invocation failed")
            action.set_error(str(e))
        return action

    <#list argumentsIn as s>
    <#if s.list()>
    <#if s.hasMember()>
    @staticmethod
    def __${s.instanceName()}s(action: ActionOperation) -> list[${s.className()}Value]:
    <#else>
    @staticmethod
    def __${s.instanceName()}s(action: ActionOperation) -> list[${s.pythonFormat()}]:
    </#if>
        argument: Optional[ArgumentOperation] = action.arguments_in.get(${s.className()}.IID)
        if argument is None:
            <#if s.optional()>
            return []
            <#else>
            raise ValueError("argument not found: " + str(${s.className()}.IID))
            </#if>
        <#if s.hasMember()>
        return [${s.className()}Value(v) for v in argument.values if isinstance(v, dict)]
        <#else>
        return [${s.pythonFormat()}(v) for v in argument.values]
        </#if>

    <#else>
    @staticmethod
    <#if s.optional()>
    def __${s.instanceName()}(action: ActionOperation) -> Optional:
    <#else>
    def __${s.instanceName()}(action: ActionOperation):
    </#if>
        argument: Optional[ArgumentOperation] = action.arguments_in.get(${s.className()}.IID)
        if argument is None:
            <#if s.optional()>
            return None
            <#else>
            raise ValueError("argument not found: " + str(${s.className()}.IID))
            </#if>
        <#if s.hasMember()>
        v = argument.values[0]
        return ${s.className()}Value(v) if isinstance(v, dict) else None
        <#else>
        return ${s.pythonFormat()}(argument.values[0])
        </#if>

    </#if>
    </#list>
