import {ServiceControlled, ServiceType} from "@openxiot/xiot-core-spec-ts";

<#list properties as s>
<#if s.className() != className>
import {${s.className()}} from "./properties/${s.className()}";
<#else>
import {${s.className()} as Property${s.className()}} from "./properties/${s.className()}";
</#if>
</#list>

<#list actions as s>
<#if s.className() != className>
import {${s.className()}} from "./actions/${s.className()}";
<#else>
import {${s.className()} as Action${s.className()}} from "./actions/${s.className()}";
</#if>
</#list>

<#list events as s>
<#if s.className() != className>
import {${s.className()}} from "./events/${s.className()}";
<#else>
import {${s.className()} as Event${s.className()}} from "./events/${s.className()}";
</#if>
</#list>

/**
 * Service: ${comment}
 */
export class ${className} extends ServiceControlled {

    public static IID: number = ${iid};
    public static TYPE: string = "${serviceType}";

    public constructor() {
        super(${className}.IID, new ServiceType(${className}.TYPE), new Map<string, string>(), [], [], []);

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>

        <#list properties as s>
        <#if s.className() != className>
        this.properties.set(${s.className()}.IID, new ${s.className()}());
        <#else>
        this.properties.set(Property${s.className()}.IID, new Property${s.className()}());
        </#if>
        </#list>

        <#list actions as s>
        <#if s.className() != className>
        this.actions.set(${s.className()}.IID, new ${s.className()}());
        <#else>
        this.actions.set(Action${s.className()}.IID, new Action${s.className()}());
        </#if>
        </#list>

        <#list events as s>
        <#if s.className() != className>
        this.events.set(${s.className()}.IID, new ${s.className()}(${className}.IID));
        <#else>
        this.events.set(Event${s.className()}.IID, new Event${s.className()}(${className}.IID));
        </#if>
        </#list>
    }
<#list properties as s>
<#if s.className() != className>

    /**
     * Property: ${s.comment()}
     */
    public _${s.instanceName()}(): ${s.className()} {
        const p = this.properties.get(${s.className()}.IID);
        if (p instanceof ${s.className()}) {
            return p;
        } else {
            throw new Error('${s.className()} not found!');
        }
    }
</#if>
</#list>
<#list actions as s>
<#if s.className() != className>

    /**
     * Action: ${s.comment()}
     */
    public _${s.instanceName()}(): ${s.className()} {
        const a = this.actions.get(${s.className()}.IID);
        if (a instanceof ${s.className()}) {
            return a;
        } else {
            throw new Error('${s.className()} not found!');
        }
    }
</#if>
</#list>
<#list events as s>
<#if s.className() != className>

    /**
     * Event: ${s.comment()}
     */
    public _${s.instanceName()}(): ${s.className()} {
        const e = this.events.get(${s.className()}.IID);
        if (e instanceof ${s.className()}) {
            return e;
        } else {
            throw new Error('${s.className()} not found!');
        }
    }
</#if>
</#list>
}
