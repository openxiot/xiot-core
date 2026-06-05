package ${packageName};

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

<#list argumentsIn as s>
import ${propertiesPackageName}.${s.className()};
</#list>
<#list argumentsOut as s>
import ${propertiesPackageName}.${s.className()};
</#list>

import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.ActionControlled;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.ActionID;

import io.vertx.core.Future;
import io.vertx.core.Promise;

/**
 * Action: ${comment}
 */
public class ${className} extends ActionControlled {

    public static final int IID = ${iid};
    public static final String TYPE = "${actionType}";
    private Invocation invocation;

    public ${className}() {
        super(IID, new ActionType(TYPE));

        <#list descriptions as d>
        super.description().put("${d.name()}", "${d.value()}");
        </#list>
    }

    public void doInvoke(Invocation invocation) {
        this.invocation = invocation;
    }

    @Override
    public Future<ActionOperation> invoke(ActionOperation action) {
        Promise<ActionOperation> promise = Promise.promise();

        try {
    <#if hasArgumentsIn>
        <#list argumentsIn as s>
        <#if s.list()>
            <#if s.hasMember()>
        List<${s.className()}.Value> ${s.instanceName()}s = ${s.instanceName()}s(action.in());
            <#else>
        List<${s.javaFormat()}> ${s.instanceName()}s = ${s.instanceName()}s(action.in());
            </#if>
        <#else>
            <#if s.hasMember()>
        ${s.className()}.Value ${s.instanceName()} = ${s.instanceName()}(action.in());
            <#else>
        ${s.javaFormat()} ${s.instanceName()} = ${s.instanceName()}(action.in());
            </#if>
        </#if>
        </#list>

            invocation.invoke(action.aid(), ${argumentsInForCall})
    <#else>
            invocation.invoke(action.aid())
    </#if>
                <#if hasArgumentsOut>
                .onSuccess(x -> promise.complete(action.out(x.toArguments())))
                <#else>
                .onSuccess(x -> promise.complete(action))
                </#if>
                .onFailure(e -> {
                    if (e instanceof IotError) {
                        IotError error = (IotError) e;
                        action.status(error.status());
                        action.description(error.description());
                    } else {
                        action.status(Status.INTERNAL_ERROR);
                        action.description(e.getMessage());
                    }

                    promise.complete(action);
                });
        } catch (IotError e) {
            action.status(e.status());
            action.description(e.description());
            promise.complete(action);
        }

        return promise.future();
    }

    public interface Invocation {

        /**
         * 调用${comment}
         *
         * @param aid actionID
         <#list argumentsInForDefinitionComments as comment>
         * @param ${comment}
         </#list>
         */
    <#if hasArgumentsOut>
        <#if hasArgumentsIn>
        Future<Result> invoke(ActionID aid, ${argumentsInForDefinition}) throws IotError;
        <#else>
        Future<Result> invoke(ActionID aid) throws IotError;
        </#if>
    <#else>
        <#if hasArgumentsIn>
        Future<Void> invoke(ActionID aid, ${argumentsInForDefinition}) throws IotError;
        <#else>
        Future<Void> invoke(ActionID aid) throws IotError;
        </#if>
    </#if>
    }

<#if hasArgumentsOut>
    /**
     * Result: Action 出参
     */
    public static class Result {
        <#list argumentsOut as s>
        // ${s.comment()}
        <#if s.list()>
            <#if s.hasMember()>
        public List<${s.className()}.Value> ${s.instanceName()}s;
            <#else>
        public List<${s.javaFormat()}> ${s.instanceName()}s;
            </#if>
        <#else>
            <#if s.hasMember()>
        public ${s.className()}.Value ${s.instanceName()};
            <#else>
        public ${s.javaFormat()} ${s.instanceName()};
            </#if>
        </#if>
        </#list>

        /**
         * Result: Action 出参
         *
        <#list argumentsOutForDefinitionComments as c>
         * @param ${c}
        </#list>
         */
        public Result(${argumentsOutForDefinition}) {
        <#list argumentsOut as s>
        <#if s.list()>
            <#if !s.optional()>
            if (${s.instanceName()}s == null || ${s.instanceName()}s.size() == 0) {
                throw new NullPointerException("参数${s.instanceName()}s不能为空");
            }
            </#if>
            this.${s.instanceName()}s = ${s.instanceName()}s;
        <#else>
            <#if !s.optional()>
            if (${s.instanceName()} == null) {
                throw new NullPointerException("参数${s.instanceName()}不能为空");
            }
            </#if>
            this.${s.instanceName()} = ${s.instanceName()};
        </#if>
        </#list>
        }

        public Collection<ArgumentOperation> toArguments() {
            List<ArgumentOperation> arguments = new ArrayList<>();

        <#list argumentsOut as s>
        <#if s.list()>
            if (${s.instanceName()}s != null) {
            <#if s.hasMember()>
                arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
            <#else>
                arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s));
            </#if>
            }
        <#else>
            <#if s.hasMember()>
            arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}.values()));
            <#else>
            arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}));
            </#if>
        </#if>
        </#list>

            return arguments;
        }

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
<#list argumentsIn as s>
<#if s.list()>
    <#if s.hasMember()>
    private List<${s.className()}.Value> ${s.instanceName()}s(Map<Integer, ArgumentOperation> argument) throws IotError {
    <#else>
    private List<${s.javaFormat()}> ${s.instanceName()}s(Map<Integer, ArgumentOperation> argument) throws IotError {
    </#if>
        ArgumentOperation _${s.iid()}  = argument.get(${s.className()}.IID);

    <#if s.optional()>
        // 可选参数
        if (_${s.iid()} == null) {
            return null;
        }

        if (_${s.iid()}.values() == null) {
            return null;
        }

        if (_${s.iid()}.values().size() == 0) {
            return null;
        }

    </#if>
        check(_${s.iid()}, ${s.min()}, ${s.max()});

    <#if s.formatString()>
        return _${s.iid()}.values().stream().map(Object::toString).collect(Collectors.toList());
    <#else>
    <#if s.hasMember()>
        return _${s.iid()}.values().stream().map(x -> new ${s.className()}.Value((Map<Integer, Object>)x)).collect(Collectors.toList());
    <#else>
        return _${s.iid()}.values().stream().map(x -> ${s.javaFormat()}.valueOf(x.toString())).collect(Collectors.toList());
    </#if>
    </#if>
    }
<#else>
    <#if s.hasMember()>
    @SuppressWarnings({"unchecked"})
    private ${s.className()}.Value ${s.instanceName()}(Map<Integer, ArgumentOperation> argument) throws IotError {
    <#else>
    @SuppressWarnings({"unchecked"})
    private ${s.javaFormat()} ${s.instanceName()}(Map<Integer, ArgumentOperation> argument) throws IotError {
    </#if>
        ArgumentOperation _${s.iid()} = argument.get(${s.className()}.IID);

    <#if s.optional()>
        // 可选参数
        if (_${s.iid()} == null) {
            return null;
        }

        if (_${s.iid()}.values() == null) {
            return null;
        }

        if (_${s.iid()}.values().size() == 0) {
            return null;
        }

    </#if>
        check(_${s.iid()}, ${s.min()}, ${s.max()});

    <#if s.formatString()>
        return _${s.iid()}.values().get(0).toString();
    <#else>
    <#if s.hasMember()>
        return new ${s.className()}.Value((Map<Integer, Object>)_${s.iid()}.values().get(0));
    <#else>
        return ${s.javaFormat()}.valueOf(_${s.iid()}.values().get(0).toString());
    </#if>
    </#if>
    }
</#if>

</#list>
<#if hasArgumentsIn>
    private void check(ArgumentOperation argument, int min, int max) throws IotError {
        if (argument == null) {
            throw new IotError(Status.ACTION_IN_ERROR, "参数没有找到");
        }

        if (argument.values() == null) {
            throw new IotError(Status.ACTION_IN_ERROR, "参数没有找到");
        }

        if (argument.values().size() < min) {
            throw new IotError(Status.ACTION_IN_ERROR, String.format("参数值太少了，最少 %d 个: %d", min, argument.piid()));
        }

        if (argument.values().size() > max) {
            throw new IotError(Status.ACTION_IN_ERROR, String.format("参数值太多了，最多 %d 个: %d", max, argument.piid()));
        }
    }
</#if>

    /*------------------------------------------------------------
     *
     * 以下代码模仿自DeviceController，方便内部调用。
     *
     *------------------------------------------------------------*/

    /**
     * 执行 Action 调用
     * <#list argumentsInForInvokeComments as c>
     * ${c}
     * </#list>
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

        ActionOperation action = new ActionOperation();

        <#list argumentsIn as s>
            <#if s.optional()>
        if (${s.instanceName()}<#if s.list()>s</#if> != null) {
                <#if s.list()>
                    <#if s.hasMember()>
            action.in().put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
                    <#else>
            action.in().put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s));
                    </#if>
                <#else>
                    <#if s.hasMember()>
            action.in().put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}.values()));
                    <#else>
            action.in().put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}));
                    </#if>
                </#if>
        }
            <#else>
        if (${s.instanceName()}<#if s.list()>s</#if> == null <#if s.list()>|| ${s.instanceName()}s.size() == 0</#if>) {
            throw new NullPointerException("参数${s.instanceName()}<#if s.list()>s</#if>不能为空");
        }

                <#if s.list()>
                    <#if s.hasMember()>
        action.in().put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
                    <#else>
        action.in().put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s));
                    </#if>
                <#else>
                    <#if s.hasMember()>
        action.in().put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}.toMap()));
                    <#else>
        action.in().put(${s.className()}.IID, new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}));
                    </#if>
                </#if>
            </#if>
        </#list>

        this.invoke(action)
            .onSuccess(x -> {
                if (x.isNotError()) {
                <#if hasArgumentsOut>
                    promise.complete(new Result(x.out()));
                <#else>
                    promise.complete();
                </#if>
                } else {
                    promise.fail(new IotError(x.status(), x.description()));
                }
            })
            .onFailure(promise::fail);

        return promise.future();
    }
}
