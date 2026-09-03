import {ActionController, ActionType, Argument, ArgumentOperation} from "@openxiot/xiot-core-spec-ts";

<#list argumentsIn as s>
<#if s.hasMember()>
import {${s.className()}Value} from "../properties/${s.className()}";
</#if>
</#list>

<#list argumentsOut as s>
<#if s.hasMember()>
import {${s.className()}Value} from "../properties/${s.className()}";
</#if>
</#list>

/**
 * Action: ${comment}
 */
export class ${className} extends ActionController {

    public static IID: number = ${iid};
    public static TYPE: string = "${actionType}";

    public constructor() {
        super(
            ${className}.IID,
            new ActionType(${className}.TYPE),
            new Map<string, string>(),
            [<#list argumentsIn as s>Argument.of(${s.iid()}, ${s.min()}, ${s.max()})<#if s?has_next>, </#if></#list>],
            [<#list argumentsOut as s>Argument.of(${s.iid()}, ${s.min()}, ${s.max()})<#if s?has_next>, </#if></#list>]
        );

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>
    }
<#if hasArgumentsIn>

    /*
     * 执行 Action 调用
<#list argumentsInForInvokeComments as c>
     * ${c}
</#list>
     */
    public invoke(${argumentsInForInvoke}): Promise<Map<number, ArgumentOperation>> {
        const theArguments: Map<number, ArgumentOperation> = new Map<number, ArgumentOperation>();

        <#list argumentsIn as s>
        theArguments.set(${s.iid()}, new ArgumentOperation(${s.iid()}, ${s.argumentValue()}));
        </#list>

        return this.invoker.call(this.iid, theArguments);
    }
</#if>
}
