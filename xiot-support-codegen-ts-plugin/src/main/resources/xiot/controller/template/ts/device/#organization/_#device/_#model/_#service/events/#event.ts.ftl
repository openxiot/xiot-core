
import {
  ArgumentOperation,
  EventType,
  EventController,
  EventOperation
} from "@gkct/xiot-core-spec-ts";

<#list arguments as s>
import {${s.className()}} from "../properties/${s.className()}";
</#list>

<#list arguments as s>
    <#if s.dataFormat() == "COMBINATION">
        <#if s.list()>
import {${s.className}Value} from "../properties/${s.className()}";
        </#if>
    </#if>
</#list>

/**
 * Event: ${comment}
 */
export class ${className} extends EventController {

    public static IID = ${iid};
    public static TYPE = "${eventType}";
    private observer!: ${observer};

    public constructor() {
        super(${className}.IID, new EventType(${className}.TYPE), new Map<string, string>(), []);

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>
    }

    public override handleEventOccurred(o: EventOperation): void {
        try {
            if (this.observer !== undefined) {
                <#list arguments as s>
                <#if s.dataFormat() == "COMBINATION">
                <#if s.list()>
                const ${s.instanceName()}s: ${s.className()}Value[] = this._${s.instanceName()}s(o);
                <#else>
                    <#if s.optional()>
                const ${s.instanceName()}: ${s.className()}Value | null = this._${s.instanceName()}(o);
                    <#else>
                const ${s.instanceName()}: ${s.className()}Value = this._${s.instanceName()}(o);
                    </#if>
                </#if>
                <#else>
                <#if s.list()>
                const ${s.instanceName()}s: ${s.tsFormat()}[] = this._${s.instanceName()}s(o);
                <#else>
                    <#if s.optional()>
                const ${s.instanceName()}: ${s.tsFormat()} | null = this._${s.instanceName()}(o);
                    <#else>
                const ${s.instanceName()}: ${s.tsFormat()} = this._${s.instanceName()}(o);
                    </#if>
                </#if>
                </#if>
                </#list>
                this.observer(${argumentsInForEvent});
            }
        } catch (e: any) {
            console.error(e);
        }
    }

    <#list arguments as s>
    <#if s.dataFormat() == "COMBINATION">
    <#if s.list()>
    private _${s.instanceName()}s(o: EventOperation): ${s.className()}Value[] {
        const theArgument: ArgumentOperation | undefined = o.arguments.get(${s.className()}.IID);
        if (theArgument === undefined) {
             throw new Error("argument not found: " + ${s.className()}.IID);
        }

        const objects: any[] = theArgument.values;
        if (objects.length == 0) {
            throw new Error("argument values is empty: " + ${s.className()}.IID);
        }

        const values: ${s.className()}Value[] = [];
        for (let value of objects) {
            if (value instanceof Map) {
                values.push(new ${s.className()}Value((Map<Integer, Object>)value));
            } else {
                console.error("argument value invalid: " + (typeof value));
            }
        }

        return values;
    }
    <#else>
        <#if s.optional()>
    private _${s.instanceName()}(o: EventOperation): ${s.className()}Value | null {
        <#else>
    private _${s.instanceName()}(o: EventOperation): ${s.className()}Value {
        </#if>
        const theArgument: ArgumentOperation | undefined = o.arguments.get(${s.className()}.IID);
        if (theArgument === undefined) {
        <#if s.optional()>
            return null;
        <#else>
            throw new Error("argument not found: " + ${s.className()}.IID);
        </#if>
        }

        const objects: any[] = theArgument.values;
        if (objects.length == 0) {
            throw new Error("argument values is empty: " + ${s.className()}.IID);
        }

        // max: 1
        if (objects.length > 1) {
            throw new Error("argument values.size > 1: " + ${s.className()}.IID);
        }

        const value = objects[0];
        if (! (value instanceof Map) {
            throw Error("argument value invalid: " + (typeof value));
        }

        return new ${s.className()}.Value((Map<number, Object>)value);
    }
    </#if>
    <#else>
    <#if s.list()>
    private _${s.instanceName()}s(o: EventOperation): ${s.tsFormat()}[] {
        const theArgument: ArgumentOperation | undefined = o.arguments.get(${s.className()}.IID);
        if (theArgument === undefined) {
            throw new Error("argument not found: " + ${s.className()}.IID);
        }

        const objects: any[] = theArgument.values;
        if (objects.length == 0) {
            throw new Error("argument values is empty: " + ${s.className()}.IID);
        }

        const values: ${s.tsFormat()}[] = [];
        for (let value of objects) {
            if (value instanceof ${s.tsFormat()}) {
                values.push(value);
            } else {
                console.error("argument value invalid: " + (typeof value));
            }
        }

        return values;
    }
    <#else>
        <#if s.optional()>
    private _${s.instanceName()}(o: EventOperation): ${s.tsFormat()} | null {
        <#else>
    private _${s.instanceName()}(o: EventOperation): ${s.tsFormat()} {
        </#if>
        const theArgument: ArgumentOperation | undefined = o.arguments.get(${s.className()}.IID);
        if (theArgument === undefined) {
            <#if s.optional()>
            return null;
            <#else>
            throw new Error("argument not found: " + ${s.className()}.IID);
            </#if>
        }

        const objects: any[] = theArgument.values;
        if (objects.length == 0) {
            throw new Error("argument values is empty: " + ${s.className()}.IID);
        }

        // max: 1
        if (objects.length > 1) {
            throw new Error("argument values.size > 1: " + ${s.className()}.IID);
        }

        const value = objects[0];
        if (! (value instanceof ${s.tsFormat()})) {
            throw new Error("argument value invalid: " + (typeof value));
        }

        return value;
    }
    </#if>
    </#if>

    </#list>
}
