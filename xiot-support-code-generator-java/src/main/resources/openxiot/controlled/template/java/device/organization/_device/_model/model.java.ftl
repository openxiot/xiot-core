package ${packageName};

<#list services as s>
import ${s.packageName()}.${s.className()};
</#list>

import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.DeviceControlled;

/**
 * ${comment}
 */
public class ${className} extends DeviceControlled {

    public static final String TYPE = "${deviceType}";

    public ${className}(String did) {
        this(did, new Summary(TYPE));
    }

    public ${className}(String did, Summary summary) {
        this();
        super.did(did);
        super.summary(summary);
    }

    public ${className}() {
        super(new DeviceType(TYPE));

    <#list descriptions as d>
        super.description().put("${d.name()}", "${d.value()}");
    </#list>

    <#list services as s>
        super.services().put(${s.className()}.IID, new ${s.className()}(this::did));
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
