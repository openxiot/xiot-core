import {Argument, ArgumentOperation, EventControlled, EventOperation, EventType} from "@openxiot/xiot-core-spec-ts";

<#list arguments as s>
<#if s.hasMember()>
import {${s.className()}Value} from "../properties/${s.className()}";
</#if>
</#list>

/**
 * Event: ${comment}
 */
export class ${className} extends EventControlled {

    public static IID: number = ${iid};
    public static TYPE: string = "${eventType}";
    private siid: number;

    public constructor(siid: number) {
        super(
            ${className}.IID,
            new EventType(${className}.TYPE),
            new Map<string, string>(),
            [<#list arguments as s>Argument.of(${s.iid()}, ${s.min()}, ${s.max()})<#if s?has_next>, </#if></#list>]
        );
        this.siid = siid;

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>
    }

    /**
     * 触发事件。
     *
     * @param _deviceId deviceId
     <#list argumentsInForDefinitionComments as c>
     * ${c}
     </#list>
     */
    public trigger(_deviceId: string<#if arguments?has_content>, ${argumentsInForDefinition}</#if>): void {
        const operation: EventOperation = new EventOperation();
        operation.eid.did = _deviceId;
        operation.eid.siid = this.siid;
        operation.eid.iid = ${className}.IID;

        <#list arguments as s>
        operation.arguments.set(${s.iid()}, new ArgumentOperation(${s.iid()}, ${s.argumentValue()}));
        </#list>

        this.doOccurred(operation);
    }
}
