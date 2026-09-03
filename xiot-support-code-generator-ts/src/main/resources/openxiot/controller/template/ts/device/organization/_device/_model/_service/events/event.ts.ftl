import {
    Argument,
    EventController,
    EventOperation,
    EventType
} from "@openxiot/xiot-core-spec-ts";

<#list arguments as s>
<#if s.hasMember()>
import {${s.className()}Value} from "../properties/${s.className()}";
</#if>
</#list>

/**
 * Event: ${comment}
 */
export class ${className} extends EventController {

    public static IID: number = ${iid};
    public static TYPE: string = "${eventType}";
    private observer: (${observer}) | null = null;

    public constructor() {
        super(
            ${className}.IID,
            new EventType(${className}.TYPE),
            new Map<string, string>(),
            [<#list arguments as s>Argument.of(${s.iid()}, ${s.min()}, ${s.max()})<#if s?has_next>, </#if></#list>]
        );

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>
    }

    public setObserver(observer: ${observer}): void {
        this.observer = observer;
    }

    public handleEventOccurred(o: EventOperation): void {
        if (this.observer != null) {
            <#if arguments?has_content>
            this.observer(<#list arguments as s><#if s.hasMember()><#if s.list()>o.getArgumentWithCheck(${s.iid()}).values.map(x => ${s.className()}Value.of(x as Map<number, any>))<#else>${s.className()}Value.of(o.getArgumentWithCheck(${s.iid()}).values[0] as Map<number, any>)</#if><#else>o.getArgumentWithCheck(${s.iid()}).values<#if !s.list()>[0]</#if></#if><#if s?has_next>, </#if></#list>);
            <#else>
            this.observer();
            </#if>
        }
    }
}
