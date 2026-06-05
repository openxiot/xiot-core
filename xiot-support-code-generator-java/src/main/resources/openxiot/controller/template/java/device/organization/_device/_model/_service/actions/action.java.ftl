package ${packageName};

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

<#list argumentsIn as s>
import ${propertiesPackageName}.${s.className()};
</#list>
<#list argumentsOut as s>
import ${propertiesPackageName}.${s.className()};
</#list>

import cn.geekcity.xiot.spec.definition.property.data.value.Vcombination;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.ActionController;

import io.vertx.core.Future;
import io.vertx.core.Promise;

/**
 * Action: ${comment}
 */
public class ${className} extends ActionController {

    private static final String TAG = "${className}";
    public static final int IID = ${iid};
    public static final String TYPE = "${actionType}";

    public ${className}() {
        super(IID, new ActionType(TYPE));

        <#list descriptions as d>
        super.description().put("${d.name()}", "${d.value()}");
        </#list>
    }

    /*
     * 执行 Action 调用
     <#list argumentsInForInvokeComments as c>
     * ${c}
     </#list>
     */
    <#if hasArgumentsOut>
    public Future<Result> invoke(${argumentsInForInvoke}) {
    <#else>
    public Future<Void> invoke(${argumentsInForInvoke}) {
    </#if>
        <#if hasArgumentsOut>
        Promise<Result> promise = Promise.promise();
        <#else>
        Promise<Void> promise = Promise.promise();
        </#if>

        Map<Integer, ArgumentOperation> arguments = new HashMap<>();
        <#list argumentsIn as s>

        <#if s.optional()>
        if (${s.instanceName()}<#if s.list()>s</#if> != null) {
            <#if s.list()>
                <#if s.hasMember()>
            arguments.put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
                <#else>
            arguments.put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s));
                </#if>
            <#else>
                <#if s.hasMember()>
            arguments.put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}.toMap()));
                <#else>
            arguments.put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}));
                </#if>
            </#if>
        }
        <#else>
        if (${s.instanceName()}<#if s.list()>s</#if> == null <#if s.list()>|| ${s.instanceName()}s.size() == 0</#if>) {
            throw new NullPointerException("参数${s.instanceName()}<#if s.list()>s</#if>不能为空");
        }

        <#if s.list()>
            <#if s.hasMember()>
        arguments.put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
            <#else>
        arguments.put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s));
            </#if>
        <#else>
            <#if s.hasMember()>
        arguments.put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}.toMap()));
            <#else>
        arguments.put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}));
            </#if>
        </#if>
        </#if>
        </#list>

        super.invoker()
                .call(this.iid(), arguments)
                <#if hasArgumentsOut>
                .onSuccess(x -> promise.complete(new Result(x)))
                <#else>
                .onSuccess(x -> promise.complete())
                </#if>
                .onFailure(promise::fail);

        return promise.future();
    }

    <#if hasArgumentsOut>
    /**
     * Result: Action 出参
     */
    public static class Result {
        <#list argumentsOut as s>
        <#if s.list()>
        // ${s.comment()}列表
            <#if s.hasMember()>
        public List<${s.className()}.Value> ${s.instanceName()}s;
            <#else>
        public List<${s.javaFormat()}> ${s.instanceName()}s;
            </#if>
        <#else>
        // ${s.comment()}
            <#if s.hasMember()>
        public ${s.className()}.Value ${s.instanceName()};
            <#else>
        public ${s.javaFormat()} ${s.instanceName()};
            </#if>
        </#if>
        </#list>

        @SuppressWarnings({"unchecked"})
        public Result(Map<Integer, ArgumentOperation> result) {
            <#list argumentsOut as s>

            ArgumentOperation _${s.iid()} = result.get(${s.className()}.IID);

            if (_${s.iid()} != null) {
                <#if s.list()>
                <#if s.formatString()>
                ${s.instanceName()}s = _${s.iid()}.values().stream().map(Object::toString).collect(Collectors.toList());
                <#else>
                <#if s.javaFormat() != "Object">
                ${s.instanceName()}s = _${s.iid()}.values().stream().map(x -> ${s.javaFormat()}.valueOf(x.toString())).collect(Collectors.toList());
                <#else>
                <#if s.hasMember()>
                ${s.instanceName()}s = _${s.iid()}.values().stream().map(x -> {
                    if (x instanceof Map) {
                        return new ${s.className()}.Value((Map<Integer, Object>) x);
                    }

                    throw new IllegalArgumentException("result error, illegal type: " + x.getClass());
                }).collect(Collectors.toList());
                <#else>
                ${s.instanceName()}s = new ArrayList<>(_${s.iid()}.values());
                </#if>
                </#if>
                </#if>
                <#else>
                <#if s.formatString()>
                ${s.instanceName()} = _${s.iid()}.values().get(0).toString();
                <#else>
                <#if s.javaFormat() != "Object">
                ${s.instanceName()} = ${s.javaFormat()}.valueOf(_${s.iid()}.values().get(0).toString());
                <#else>
                <#if s.hasMember()>
                ${s.instanceName()} = new ${s.className()}.Value((Map<Integer, Object>)_${s.iid()}.values().get(0));
                <#else>
                ${s.instanceName()} = ${s.javaFormat()}.valueOf(_${s.iid()}.values().get(0).toString());
                </#if>
                </#if>
                </#if>
                </#if>
            } else {
                System.out.println("result error, not found: " + ${s.className()}.IID);
            }
            </#list>
        }
    }
    </#if>
}
