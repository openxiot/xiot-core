import {DeviceControlled, DeviceType} from "@openxiot/xiot-core-spec-ts";

<#list services as s>
import {${s.className()}} from "./${s.folderName()}/${s.className()}";
</#list>

/**
 * ${comment}
 */
export class ${className} extends DeviceControlled {

    public static TYPE: string = "${deviceType}";

    public constructor() {
        super(new DeviceType(${className}.TYPE), new Map<string, string>(), []);

        <#list descriptions as d>
        this.description.set("${d.name()}", "${d.value()}");
        </#list>

        <#list services as s>
        this.services.set(${s.className()}.IID, new ${s.className()}());
        </#list>
    }
<#list services as s>

    /**
     * ${s.comment()}
     */
    public _${s.instanceName()}(): ${s.className()} {
        const s = this.services.get(${s.className()}.IID);
        if (s instanceof ${s.className()}) {
            return s;
        } else {
            throw new Error('${s.className()} not found!');
        }
    }
</#list>
}
