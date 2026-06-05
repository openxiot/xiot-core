from typing import Optional, Dict

from xiot_core.support.typedef.controller.operator.action_invoker_wrapper import ActionInvokerWrapper
from xiot_core.spec.typedef.operation.argument_operation import ArgumentOperation
from xiot_core.spec.typedef.definition.urn.action_type import ActionType
from xiot_core.support.typedef.controller.action_controller import ActionController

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
class ${className}(ActionController):
    IID: int = ${iid}
    TYPE: str = "${actionType}"

    def __init__(self):
        super().__init__(self.IID, ActionType(string = self.TYPE))
        <#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
        </#list>

<#if hasArgumentsOut>
    # Action 出参
    class Result:
    <#list argumentsOut as s>
        <#if s.list()>
        # ${s.comment()}列表
            <#if s.hasMember()>
        ${s.instanceName()}s: list[${s.className()}Value]
            <#else>
        ${s.instanceName()}s: list[${s.pythonFormat()}]
            </#if>
        <#else>
        # ${s.comment()}
            <#if s.hasMember()>
        ${s.instanceName()}: ${s.className()}Value
            <#else>
        ${s.instanceName()}: ${s.pythonFormat()}
            </#if>
        </#if>
    </#list>

        def __init__(self, result: Dict[int, ArgumentOperation]):
    <#list argumentsOut as s>
            _${s.iid()}: Optional[ArgumentOperation] = result[${s.className()}.IID]
            if _${s.iid()} is not None:
    <#if s.list()>
        <#if s.formatString()>
                self.${s.instanceName()}s = [${s.pythonFormat()}(item) for item in _${s.iid()}.values]
        <#else>
            <#if s.pythonFormat() != "dict">
                <#if s.pythonFormat() == "str">
                self.${s.instanceName()}s = [${s.pythonFormat()}(item) for item in _${s.iid()}.values]
                <#else>
                self.${s.instanceName()}s = [${s.pythonFormat()}(str(item)) for item in _${s.iid()}.values]
                </#if>
            <#else>
                <#if s.hasMember()>
                self.${s.instanceName()}s = [${s.className()}Value(value=v) for v in _${s.iid()}.values if isinstance(v, dict)]
                <#else>
                self.${s.instanceName()}s = list[_${s.iid()}.values()]
                </#if>
            </#if>
        </#if>
    <#else>
                v = _${s.iid()}.values[0]
        <#if s.formatString()>
                if isinstance(v, ${s.pythonFormat()}):
                    self.${s.instanceName()} = v
        <#else>
            <#if s.pythonFormat() != "dict">
                if isinstance(v, ${s.pythonFormat()}):
                    self.${s.instanceName()} = v
            <#else>
                <#if s.hasMember()>
                if isinstance(v, dict):
                    self.${s.instanceName()} = ${s.className()}Value(v)
                <#else>
                    self.${s.instanceName()} = ${s.pythonFormat()}.valueOf(_${s.iid()}.values().get(0).toString())
                </#if>
            </#if>
        </#if>
    </#if>
            else:
                _LOGGER.error("result error, not found: %s.IID}", ${s.className()})

</#list>
            return
</#if>

    # 执行 Action 调用
<#if hasArgumentsOut>
    async def invoke(self, ${argumentsInForInvoke}) -> Result:
<#else>
    async def invoke(self, ${argumentsInForInvoke}):
</#if>
        arguments: Dict[int, ArgumentOperation] = {}
<#list argumentsIn as s>

    <#if s.optional()>
        if ${s.instanceName()}<#if s.list()>s</#if> is None:
        <#if s.list()>
            <#if s.hasMember()>
            arguments[${s.className()}.IID] = ArgumentOperation(${s.className()}.IID, values = ${s.instanceName()}s.stream().map(${s.className()}Value::toMap).collect(Collectors.toList())))
            <#else>
            arguments[${s.className()}.IID] = ArgumentOperation(${s.className()}.IID, values = ${s.instanceName()}s))
            </#if>
        <#else>
            <#if s.hasMember()>
            arguments[${s.className()}.IID] = ArgumentOperation(${s.className()}.IID, value = ${s.instanceName()}.to_map()))
            <#else>
            arguments[${s.className()}.IID] = ArgumentOperation(${s.className()}.IID, value = ${s.instanceName()})
            </#if>
        </#if>
    <#else>
        if ${s.instanceName()}<#if s.list()>s</#if> is None<#if s.list()> or len(${s.instanceName()}s) == 0</#if>:
            raise ValueError("参数${s.instanceName()}<#if s.list()>s</#if>不能为空")
        <#if s.list()>
            <#if s.hasMember()>
        arguments[${s.className()}.IID] = ArgumentOperation(piid = ${s.className()}.IID, values = ${s.instanceName()}s.stream().map(${s.className()}Value::toMap).collect(Collectors.toList())))
            <#else>
        arguments[${s.className()}.IID] = ArgumentOperation(piid = ${s.className()}.IID, values = ${s.instanceName()}s)
            </#if>
        <#else>
            <#if s.hasMember()>
        arguments[${s.className()}.IID] = ArgumentOperation(piid = ${s.className()}.IID, value = ${s.instanceName()}.to_map())
            <#else>
        arguments[${s.className()}.IID] = ArgumentOperation(piid = ${s.className()}.IID, value = ${s.instanceName()})
            </#if>
        </#if>
    </#if>
</#list>

        invocation: Optional[ActionInvokerWrapper] = self.invoker
        if invocation is None:
            raise ValueError("invoker is None")

<#if hasArgumentsOut>
        out: Dict[int, ArgumentOperation] = await invocation.call(self.iid, arguments)
        return ${className}.Result(out)
<#else>
        await invocation.call(self.iid, arguments)
</#if>