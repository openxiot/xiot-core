import {ServiceController, ServiceType} from "@gkct/xiot-core-spec-ts";

<#list properties as s>
<#if s.className() != className>
import {${s.className()}} from "./properties/${s.className()}";
</#if>
</#list>

<#list actions as s>
<#if s.className() != className>
import {${s.className()}} from "./actions/${s.className()}";
</#if>
</#list>

<#list events as s>
<#if s.className() != className>
import {${s.className()}} from "./events/${s.className()}";
</#if>
</#list>

/**
 * Service: ${comment}
 */
export class ${className} extends ServiceController {

    public static IID = ${iid};
    public static TYPE = "${serviceType}";

    public constructor() {
        super(${className}.IID, new ServiceType(${className}.TYPE), new Map<string, string>(), [], [], []);

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>

        <#list properties as s>
        <#if s.className() != className>
        this.properties.set(${s.className()}.IID, new ${s.className()}());
        <#else>
        this.properties.set(${s.className()}.IID, new ${packageName}.properties.${s.className()}());
        </#if>
        </#list>

        <#list actions as s>
        <#if s.className() != className>
        this.actions.set(${s.className()}.IID, new ${s.className()}());
        <#else>
        this.actions.set(${s.className()}.IID, new ${packageName}.actions.${s.className()}());
        </#if>
        </#list>

        <#list events as s>
        <#if s.className() != className>
        this.events.set(${s.className()}.IID, new ${s.className()}());
        <#else>
        this.events.set(${s.className()}.IID, new ${packageName}.events.${s.className()}());
        </#if>
        </#list>
    }

    <#list properties as s>
    /**
     * Property: ${s.comment()}
     */
    <#if s.className() != className>
    public _${s.instanceName()}(): ${s.className()} {
        const p = this.properties.get(${s.className()}.IID);
        if (p instanceof ${s.className()}) {
            return p;
        } else {
            throw new Error('${s.className()} invalid!');
        }
    }
    <#else>
    public _${s.instanceName()}(): ${packageName}.properties.${s.className()} {
        return (${packageName}.properties.${s.className()}) properties().get(${packageName}.properties.${s.className()}.IID);
    }
    </#if>

    </#list>
    <#list actions as s>
    /**
     * Action: ${s.comment()}
     */
    <#if s.className() != className>
    public _${s.instanceName()}(): ${s.className()} {
        const a = this.actions.get(${s.className()}.IID);
        if (a instanceof ${s.className()}) {
            return a;
        } else {
            throw new Error('${s.className()} invalid!');
        }
    }
    <#else>
    public _${s.instanceName()}(): ${packageName}.actions.${s.className()} {
        return (${packageName}.actions.${s.className()}) actions().get(${packageName}.actions.${s.className()}.IID);
    }
    </#if>

    </#list>
    <#list events as s>
    /*
     * Event: ${s.comment()}
     */
    <#if s.className() != className>
    public _${s.instanceName()}(): ${s.className()} {
        const e = this.events.get(${s.className()}.IID);
        if (e instanceof ${s.className()}) {
            return e;
        } else {
            throw new Error('${s.className()} invalid!');
        }
    }
    <#else>
    public  _${s.instanceName()}(): ${packageName}.events.${s.className()} {
        return (${packageName}.events.${s.className()}) events().get(${packageName}.events.${s.className()}.IID);
    }
    </#if>

    </#list>
}
