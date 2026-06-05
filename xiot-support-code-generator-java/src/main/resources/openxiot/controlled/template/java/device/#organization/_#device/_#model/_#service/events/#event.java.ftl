package ${packageName};

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

<#list arguments as s>
import ${propertiesPackageName}.${s.className()};
</#list>
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.xid.EventID;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.EventControlled;

/**
 * Event: ${comment}
 */
public class ${className} extends EventControlled {

    public static final int IID = ${iid};
    public static final String TYPE = "${eventType}";
    private final int siid;

    public ${className}(int siid) {
        super(IID, new EventType(TYPE));

        <#list descriptions as d>
        super.description().put("${d.name()}", "${d.value()}");
        </#list>

        this.siid = siid;
    }

<#if hasArguments>
    /**
     * 触发事件
     *
     * @param _deviceId deviceId
     <#list argumentsInForDefinitionComments as comment>
     * ${comment}
     </#list>
     */
    public void trigger(String _deviceId, ${argumentsInForDefinition}) {
        for (BiConsumer<EventID, Collection<ArgumentOperation>> observer : observers.values()) {
            observer.accept(new EventID(_deviceId, siid, IID), toArguments(${argumentsInForCall}));
        }
    }
<#else>
    /**
     * 触发事件
     */
    public void trigger(String _deviceId) {
        observer.accept(new EventID(_deviceId, siid, IID), toArguments());
    }
</#if>

    private List<ArgumentOperation> toArguments(${argumentsInForDefinition}) {
        List<ArgumentOperation> arguments = new ArrayList<>();

    <#list arguments as s>
    <#if s.optional()>
        <#if s.list()>
        if (${s.instanceName()}s != null) {
            <#if s.hasMember()>
            arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
            <#else>
            arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s));
            </#if>
        }
        <#else>
        if (${s.instanceName()} != null) {
            <#if s.hasMember()>
            arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
            <#else>
            arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}));
            </#if>
        }
        </#if>
    <#else>
        <#if s.list()>
        if (${s.instanceName()}s == null || ${s.instanceName()}s.size() == 0) {
            throw new NullPointerException("参数${s.instanceName()}s不能为空");
        }
        <#if s.hasMember()>
        arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
        <#else>
        arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s));
        </#if>
        <#else>
        if (${s.instanceName()} == null) {
            throw new NullPointerException("参数${s.instanceName()}不能为空");
        }
        <#if s.hasMember()>
        arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}s.stream().map(${s.className()}.Value::toMap).collect(Collectors.toList())));
        <#else>
        arguments.add(new ArgumentOperation(${s.className()}.IID, ${s.instanceName()}));
        </#if>
        </#if>

    </#if>
    </#list>

        return arguments;
    }
}
