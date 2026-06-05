package ${packageName};

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.Map;

<#list arguments as s>
import ${propertiesPackageName}.${s.className()};
</#list>

import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.EventController;
import cn.geekcity.xiot.support.codegen.vertx.function.*;

import io.vertx.core.Handler;

/**
 * Event: ${comment}
 */
public class ${className} extends EventController {

    private static final String TAG = "${className}";
    public static final int IID = ${iid};
    public static final String TYPE = "${eventType}";
    private ${observer} observer;

    public ${className}() {
        super(IID, new EventType(TYPE));

        <#list descriptions as d>
        super.description().put("${d.name()}", "${d.value()}");
        </#list>
    }

    @Override
    public void handleEventOccurred(EventOperation o) {
        try {
            if (observer != null) {
                <#list arguments as s>
                <#if s.dataFormat() == "COMBINATION">
                <#if s.list()>
                List<${s.className()}.Value> ${s.instanceName()}s = ${s.instanceName()}s(o);
                <#else>
                ${s.className()}.Value ${s.instanceName()} = ${s.instanceName()}(o);
                </#if>
                <#else>
                <#if s.list()>
                List<${s.javaFormat()}> ${s.instanceName()}s = ${s.instanceName()}s(o);
                <#else>
                ${s.javaFormat()} ${s.instanceName()} = ${s.instanceName()}(o);
                </#if>
                </#if>
                </#list>
                observer.accept(${argumentsInForEvent});
            }
        } catch (java.lang.Exception e) {
            e.printStackTrace();
        }
    }

    public void observer(${observer} observer) {
        this.observer = observer;
    }

    <#list arguments as s>
    <#if s.dataFormat() == "COMBINATION">
    <#if s.list()>
    @SuppressWarnings({"unchecked"})
    private List<${s.className()}.Value> ${s.instanceName()}s(EventOperation o) {
        ArgumentOperation argument = o.arguments().get(${s.className()}.IID);
        if (argument == null) {
             throw new IllegalArgumentException("argument not found: " + ${s.className()}.IID);
        }

        List<Object> objects = argument.values();
        if (objects.size() == 0) {
            throw new IllegalArgumentException("argument values is empty: " + ${s.className()}.IID);
        }

        List<${s.className()}.Value> values = new ArrayList<>();
        for (Object value : objects) {
            if (value instanceof Map) {
                values.add(new ${s.className()}.Value((Map<Integer, Object>)value));
            } else {
                System.out.println("argument value invalid: " + value.getClass().getName());
            }
        }

        return values;
    }
    <#else>
    @SuppressWarnings({"unchecked"})
    private ${s.className()}.Value ${s.instanceName()}(EventOperation o) {
        ArgumentOperation argument = o.arguments().get(${s.className()}.IID);
        if (argument == null) {
        <#if s.optional()>
            return null;
        <#else>
            throw new IllegalArgumentException("argument not found: " + ${s.className()}.IID);
        </#if>
        }

        List<Object> objects = argument.values();
        if (objects.size() == 0) {
            throw new IllegalArgumentException("argument values is empty: " + ${s.className()}.IID);
        }

        // max: 1
        if (objects.size() > 1) {
            throw new IllegalArgumentException("argument values.size > 1: " + ${s.className()}.IID);
        }

        Object value = objects.get(0);
        if (! (value instanceof Map) {
            throw new IllegalArgumentException("argument value invalid: " + value.getClass().getName());
        }

        return new ${s.className()}.Value((Map<Integer, Object>)value);
    }
    </#if>
    <#else>
    <#if s.list()>
    private List<${s.javaFormat()}> ${s.instanceName()}s(EventOperation o) {
        ArgumentOperation argument = o.arguments().get(${s.className()}.IID);
        if (argument == null) {
            throw new IllegalArgumentException("argument not found: " + ${s.className()}.IID);
        }

        List<Object> objects = argument.values();
        if (objects.size() == 0) {
            throw new IllegalArgumentException("argument values is empty: " + ${s.className()}.IID);
        }

        List<${s.javaFormat()}> values = new ArrayList<>();
        for (Object value : objects) {
            if (value instanceof ${s.javaFormat()}) {
                values.add((${s.javaFormat()}) value);
            } else {
                System.out.println("argument value invalid: " + value.getClass().getName());
            }
        }

        return values;
    }
    <#else>
    private ${s.javaFormat()} ${s.instanceName()}(EventOperation o) {
        ArgumentOperation argument = o.arguments().get(${s.className()}.IID);
        if (argument == null) {
            <#if s.optional()>
            return null;
            <#else>
            throw new IllegalArgumentException("argument not found: " + ${s.className()}.IID);
            </#if>
        }

        List<Object> objects = argument.values();
        if (objects.size() == 0) {
            throw new IllegalArgumentException("argument values is empty: " + ${s.className()}.IID);
        }

        // max: 1
        if (objects.size() > 1) {
            throw new IllegalArgumentException("argument values.size > 1: " + ${s.className()}.IID);
        }

        Object value = objects.get(0);
        if (! (value instanceof ${s.javaFormat()})) {
            throw new IllegalArgumentException("argument value invalid: " + value.getClass().getName());
        }

        return (${s.javaFormat()}) value;
    }
    </#if>
    </#if>

    </#list>
}
