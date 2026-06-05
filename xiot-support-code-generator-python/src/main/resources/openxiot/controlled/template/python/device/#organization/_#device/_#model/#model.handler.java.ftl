package ${packageName};

<#list services as s>
import ${s.packageName()}.${s.className()};
import ${s.packageName()}.${s.className()}HandlerExample;
</#list>

import cn.geekcity.xiot.spec.device.Deviceg;
import cn.geekcity.xiot.support.listener.ObjectListener;

/**
 * ${comment}
 */
public class ${className}HandlerExample {

    public static ${className} createDeviceControlled (
        ObjectListener<Device> objectListener
    ) {
        ${className} deviceControlled = new ${className}();

    <#list services as s>
        set${s.className()}Handler(deviceControlled._${s.instanceName()}());
    </#list>
        return deviceControlled;
    }

<#list services as s>
    private static void set${s.className()}Handler(${s.className()} _${s.instanceName()}) {
        ${s.className()}HandlerExample handler = new ${s.className()}HandlerExample();

    <#list s.properties() as p>
    <#if p.readable() >
        _${s.instanceName()}._${p.instanceName()}().doGet(handler::doGet${p.className()});
    </#if>
    <#if p.writable() >
        _${s.instanceName()}._${p.instanceName()}().doSet(handler::doSet${p.className()});
    </#if>
    </#list>
    <#list s.actions() as a>
        _${s.instanceName()}._${a.instanceName()}().doInvoke(handler::${a.instanceName()});
    </#list>
    }

</#list>
}
