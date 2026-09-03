package ${packageName};

<#if hasActions>
import ${packageName}.actions.*;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.xid.ActionID;
</#if>
<#if hasProperties>
import ${packageName}.properties.*;
</#if>

import cn.geekcity.xiot.spec.xid.PropertyID;

import io.vertx.core.Future;

import java.util.List;

/**
 * ${comment}
 */
public class ${className}HandlerExample {
    private static final String TAG = ${className}HandlerExample.class.getSimpleName();

    <#list properties as p>
    <#if p.readable()>
    public Future<${p.javaFormat()}> doGet${p.className()}(PropertyID propertyID) {
        return null;
    }
    </#if>

    <#if p.writable()>
    public Future<Void> doSet${p.className()}(PropertyID propertyID, ${p.javaFormat()} value) {
        return null;
    }
    </#if>
    </#list>
    <#list actions as a>
    <#if a.hasArgumentsOut() >

    /** 处理${a.comment()}调用.
     *
     * @param actionID actionID
     <#list a.argumentsInForDefinitionComments() as comment>
     * @param ${comment}
     </#list>
     <#list a.argumentsOutForDefinitionComments() as comment>
     * @return ${comment}
     </#list>
     */
    <#if a.hasArgumentsIn() >
    public Future<${a.className()}.Result> ${a.instanceName()}(ActionID actionID, ${a.argumentsInForDefinition()}) throws IotError {
        <#else>
    public Future<${a.className()}.Result> ${a.instanceName()}(ActionID actionID) throws IotError {
        </#if>
        return null;
    }

    <#else>

    /** 处理${a.comment()}调用.
     *
     * @param actionID actionID
     <#list a.argumentsInForDefinitionComments() as comment>
     * @param ${comment}
     </#list>
     <#list a.argumentsOutForDefinitionComments() as comment>
     * @return ${comment}
     </#list>
     */
    <#if a.hasArgumentsIn() >
    public Future<Void> ${a.instanceName()}(ActionID actionID, ${a.argumentsInForDefinition()}) throws IotError {
        <#else>
    public Future<Void> ${a.instanceName()}(ActionID actionID) throws IotError {
        </#if>
        return null;
    }

    </#if>
    </#list>
}
