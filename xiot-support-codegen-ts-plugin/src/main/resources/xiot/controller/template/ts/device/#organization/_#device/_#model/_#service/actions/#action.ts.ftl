<#--package ${packageName};-->

<#--import java.util.HashMap;-->
<#--import java.util.List;-->
<#--import java.util.ArrayList;-->
<#--import java.util.Map;-->
<#--import java.util.stream.Collectors;-->

<#--<#list argumentsIn as s>-->
<#--import ${propertiesPackageName}.${s.className()};-->
<#--</#list>-->
<#--<#list argumentsOut as s>-->
<#--import ${propertiesPackageName}.${s.className()};-->
<#--</#list>-->

<#--import cn.geekcity.xiot.spec.definition.property.data.value.Vcombination;-->
<#--import cn.geekcity.xiot.spec.definition.urn.ActionType;-->
<#--import cn.geekcity.xiot.spec.operation.ArgumentOperation;-->
<#--import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.ActionController;-->

<#--import io.vertx.core.Future;-->
<#--import io.vertx.core.Promise;-->

import {
  ActionType,
  ActionController,
  ArgumentOperation
} from "@gkct/xiot-core-spec-ts";

<#list argumentsAll as a>
import {${a.argumentImport()}} from "../properties/${a.className()}"
</#list>

/**
 * Action: ${comment}
 */
export class ${className} extends ActionController {

    public static IID = ${iid};
    public static TYPE = "${actionType}";

    public constructor() {
        super(${className}.IID, new ActionType(${className}.TYPE), new Map<string, string>(), [], []);

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>
    }

    /*
     * 执行 Action 调用
     <#list argumentsInForInvokeComments as c>
     * ${c}
     </#list>
     */
    <#if hasArgumentsOut>
    public invoke(${argumentsInForInvoke}): Promise<ResultFor${className} >  {
    <#else>
    public invoke(${argumentsInForInvoke}): Promise<void>  {
    </#if>
<#--        <#if hasArgumentsOut>-->
<#--        Promise<Result> promise = Promise.promise();-->
<#--        <#else>-->
<#--        Promise<Void> promise = Promise.promise();-->
<#--        </#if>-->

        const theArguments: Map<number, ArgumentOperation> = new Map();
        <#list argumentsIn as s>

        <#if s.optional()>
        if (${s.instanceName()}<#if s.list()>s</#if> != null) {
            <#if s.list()>
                <#if s.hasMember()>
            theArguments.set(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, [${s.instanceName()}s.stream().map(${s.className()}Value::toMap).collect(Collectors.toList())]));
                <#else>
            theArguments.set(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, [${s.instanceName()}s]));
                </#if>
            <#else>
                <#if s.hasMember()>
            theArguments.set(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, [${s.instanceName()}.toMap()]));
                <#else>
            theArguments.set(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, [${s.instanceName()}]));
                </#if>
            </#if>
        }
        <#else>

        if (${s.instanceName()}<#if s.list()>s</#if> == null <#if s.list()>|| ${s.instanceName()}s.length == 0</#if>) {
            throw new Error("参数${s.instanceName()}<#if s.list()>s</#if>不能为空");
        }

        <#if s.list()>
            <#if s.hasMember()>
        theArguments.set(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}Value::toMap).collect(Collectors.toList())));
            <#else>
        theArguments.set(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s));
            </#if>
        <#else>
            <#if s.hasMember()>
        theArguments.set(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, [${s.instanceName()}.toMap()]));
            <#else>
        theArguments.set(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, [${s.instanceName()}]));
            </#if>
        </#if>
        </#if>
        </#list>

        return this.invoker
                .call(this.iid, theArguments)
                <#if hasArgumentsOut>
                .then(x => new ResultFor${className}(x))
                <#else>
                .then(x => {});
                </#if>
    }
}

<#if hasArgumentsOut>
/**
 * Result: Action 出参
*/
export class ResultFor${className} {

<#list argumentsOut as s>
<#if s.list()>
    // ${s.comment()}列表
    <#if s.hasMember()>
    public ${s.instanceName()}s: ${s.className()}Value[] = [];
    <#else>
    public ${s.instanceName()}s: ${s.tsFormat()}[] = [];
    </#if>
<#else>
    // ${s.comment()}
    <#if s.hasMember()>
    public ${s.instanceName()}!: ${s.className()}Value;
    <#else>
    public ${s.instanceName()}!: ${s.tsFormat()};
    </#if>
</#if>
</#list>

    public constructor(result: Map<number, ArgumentOperation>) {
    <#list argumentsOut as s>
        const _${s.iid()}: ArgumentOperation | undefined = result.get(${s.className()}.IID);

        if (_${s.iid()} !== undefined) {
        <#if s.list()>
            <#if s.formatString()>
            this.${s.instanceName()}s = _${s.iid()}.values.map(x => x.toString());
            <#else>
            <#if s.tsFormat() != "Object">
<#--            this.${s.instanceName()}s = _${s.iid()}.values.stream().map(x -> ${s.tsFormat()}.valueOf(x.toString())).collect(Collectors.toList());-->
            this.${s.instanceName()}s = _${s.iid()}.values.map(x -> ${s.tsFormat()}.parseInt(x.toString()));
            <#else>
            <#if s.hasMember()>
            for (let value of _${s.iid()}.values) {
              this.${s.instanceName()}s.push(${s.className()}Value.of(value));
            }
            <#else>
            this.${s.instanceName()}s = new ArrayList<>(_${s.iid()}.values);
            </#if>
            </#if>
            </#if>

        <#else>
            <#if s.formatString()>
            this.${s.instanceName()} = _${s.iid()}.values[0].toString();
            <#else>
            <#if s.tsFormat() != "Object">
                <#if s.tsFormat() == "Number">
            this.${s.instanceName()} = ${s.tsFormat()}.parseInt(_${s.iid()}.values[0].toString());
                <#elseif s.tsFormat() == "Boolean">
            this.${s.instanceName()} = _${s.iid()}.values[0];
                <#else>
            this.${s.instanceName()} = ${s.tsFormat()}.valueOf(_${s.iid()}.values[0].toString());
                </#if>
            <#else>
            <#if s.hasMember()>
            this.${s.instanceName()} = new ${s.className()}Value((Map<Integer, Object>)_${s.iid()}.values[0]);
            <#else>
            this.${s.instanceName()} = ${s.tsFormat()}.valueOf(_${s.iid()}.values[0].toString());
            </#if>
            </#if>
            </#if>
        </#if>
        } else {
            console.info("result error, not found: " + ${s.className()}.IID);
        }
        </#list>
    }
}
</#if>