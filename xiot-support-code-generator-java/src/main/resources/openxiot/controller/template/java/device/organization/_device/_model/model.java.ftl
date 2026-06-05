package ${packageName};

import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.DeviceController;

<#list services as s>
import ${s.packageName()}.${s.className()};
</#list>

import cn.geekcity.xiot.spec.definition.urn.DeviceType;

/**
 * ${comment}
 */
public class ${className} extends DeviceController {

    public static final String TYPE = "${deviceType}";

    public ${className}() {
        super(new DeviceType(TYPE));

        <#list descriptions as d>
        super.description().put("${d.name()}", "${d.value()}");
        </#list>

        <#list services as s>
        super.services().put(${s.className()}.IID, new ${s.className()}());
        </#list>
    }

    <#list services as s>
    /**
     * ${s.comment()}
     */
    public ${s.className()} _${s.instanceName()}() {
        return (${s.className()}) services().get(${s.className()}.IID);
    }

    </#list>
}
