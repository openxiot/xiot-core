package ${packageName};

import java.util.function.Supplier;

<#list actions as s>
<#if s.className() != className>
import ${packageName}.actions.${s.className()};
</#if>
</#list>
<#list events as s>
<#if s.className() != className>
import ${packageName}.events.${s.className()};
</#if>
</#list>
<#list properties as s>
<#if s.className() != className>
import ${packageName}.properties.${s.className()};
</#if>
</#list>

import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.ServiceControlled;

/**
 * ${comment}
 */
public class ${className} extends ServiceControlled {

    public static final int IID = ${iid};
    public static final String TYPE = "${serviceType}";

    public ${className}(Supplier<String> did) {
        super(IID, new ServiceType(TYPE));

        <#list descriptions as d>
        super.description().put("${d.name()}", "${d.value()}");
        </#list>

        <#list properties as s>
        <#if s.className() != className>
        super.properties().put(${s.className()}.IID, new ${s.className()}(did, this::iid));
        <#else>
        super.properties().put(${packageName}.properties.${s.className()}.IID, new ${packageName}.properties.${s.className()}(did, this::iid));
        </#if>
        </#list>
        <#list actions as s>
        <#if s.className() != className>
        super.actions().put(${s.className()}.IID, new ${s.className()}());
        <#else>
        super.actions().put(${packageName}.actions.${s.className()}.IID, new ${packageName}.actions.${s.className()}());
        </#if>
        </#list>
        <#list events as s>
        <#if s.className() != className>
        super.events().put(${s.className()}.IID, new ${s.className()}(IID));
        <#else>
        super.events().put(${packageName}.events.${s.className()}.IID, new ${packageName}.events.${s.className()}(IID));
        </#if>
        </#list>
    }

    <#list properties as s>
    /**
     * Property: ${s.comment()}
     */
    <#if s.className() != className>
    public ${s.className()} _${s.instanceName()}() {
        return (${s.className()}) properties().get(${s.className()}.IID);
    }
    <#else>
    public ${packageName}.properties.${s.className()} _${s.instanceName()}() {
        return (${packageName}.properties.${s.className()}) properties().get(${packageName}.properties.${s.className()}.IID);
    }
    </#if>

    </#list>
    <#list actions as s>
    /**
     * Action: ${s.comment()}
     */
    <#if s.className() != className>
    public ${s.className()} _${s.instanceName()}() {
        return (${s.className()}) actions().get(${s.className()}.IID);
    }
    <#else>
    public ${packageName}.actions.${s.className()} _${s.instanceName()}() {
        return (${packageName}.actions.${s.className()}) actions().get(${packageName}.actions.${s.className()}.IID);
    }
    </#if>

    </#list>
    <#list events as s>
    /**
     * Event: ${s.comment()}
     */
    <#if s.className() != className>
    public ${s.className()} _${s.instanceName()}() {
        return (${s.className()}) events().get(${s.className()}.IID);
    }
    <#else>
    public ${packageName}.events.${s.className()} _${s.instanceName()}() {
        return (${packageName}.events.${s.className()}) events().get(${packageName}.events.${s.className()}.IID);
    }
    </#if>

    </#list>
}
