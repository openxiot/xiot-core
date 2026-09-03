import {ActionControlled, ActionOperation, ActionType, Argument, ArgumentOperation} from "@openxiot/xiot-core-spec-ts";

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
export class ${className} extends ActionControlled {

    public static IID: number = ${iid};
    public static TYPE: string = "${actionType}";
    private _handler: ((${argumentsInForDefinition}) => Promise<Map<number, ArgumentOperation> | null>) | null = null;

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

    /**
     * 注册处理函数，处理 Action 调用。
     *
     <#list argumentsInForDefinitionComments as c>
     * @param ${c}
     </#list>
     * @returns 出参；没有出参时返回 null
     */
    public onInvoke(handler: ((${argumentsInForDefinition}) => Promise<Map<number, ArgumentOperation> | null>)): void {
        this._handler = handler;
    }

    /**
     * 设备侧收到 Action 调用时由框架回调；解析入参后转发给 onInvoke 注册的处理函数。
     */
    public async invoke(action: ActionOperation): Promise<ActionOperation> {
        if (this._handler == null) {
            console.error("action handler not found: " + ${className}.TYPE);
            return action;
        }

        try {
    <#if argumentsIn?has_content>
            <#list argumentsIn as s>
            const __argument${s.iid()}: ArgumentOperation | undefined = action.in.get(${s.iid()});
    <#if s.optional()>
            const ${s.instanceName()}<#if s.list()>s</#if>: <#if s.hasMember()>${s.className()}Value<#else>${s.tsFormat()}</#if><#if s.list()>[]</#if> | null = __argument${s.iid()} == null ? null : <#if s.hasMember()><#if s.list()>__argument${s.iid()}.values.map(x => ${s.className()}Value.of(x as Map<number, any>))<#else>${s.className()}Value.of(__argument${s.iid()}.values[0] as Map<number, any>)</#if><#else><#if s.list()>__argument${s.iid()}.values as ${s.tsFormat()}[]<#else>__argument${s.iid()}.values[0] as ${s.tsFormat()}</#if></#if>;
    <#else>
            if (__argument${s.iid()} == null) {
                throw new Error(`argument not found: ${s.iid()}`);
            }
            const ${s.instanceName()}<#if s.list()>s</#if>: <#if s.hasMember()>${s.className()}Value<#else>${s.tsFormat()}</#if><#if s.list()>[]</#if> = <#if s.hasMember()><#if s.list()>__argument${s.iid()}.values.map(x => ${s.className()}Value.of(x as Map<number, any>))<#else>${s.className()}Value.of(__argument${s.iid()}.values[0] as Map<number, any>)</#if><#else><#if s.list()>__argument${s.iid()}.values as ${s.tsFormat()}[]<#else>__argument${s.iid()}.values[0] as ${s.tsFormat()}</#if></#if>;
    </#if>
            </#list>
    </#if>

            const result = await this._handler(${argumentsInForCall});

            if (result != null && result.size > 0) {
                action.setArgumentsOut(Array.from(result.values()));
            }
        } catch (e) {
            console.error("action invoke failed: " + ${className}.TYPE, e);
        }

        return action;
    }
}
