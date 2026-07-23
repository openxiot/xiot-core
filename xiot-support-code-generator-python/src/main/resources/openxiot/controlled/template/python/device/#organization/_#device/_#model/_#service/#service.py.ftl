from xiot_core.spec.typedef.definition.urn.service_type import ServiceType
from xiot_core.support.typedef.controlled.service_controlled import ServiceControlled

<#list actions as s>
    <#if s.className() != className>
from .actions.${s.fileName()} import ${s.className()}
    <#else>
from .actions.${s.fileName()} import ${s.className()} as Action${s.className()}
    </#if>
</#list>

<#list events as s>
    <#if s.className() != className>
from .events.${s.fileName()} import ${s.className()}
    <#else>
from .events.${s.fileName()} import ${s.className()} as Event${s.className()}
    </#if>
</#list>

<#list properties as s>
    <#if s.className() != className>
from .properties.${s.fileName()} import ${s.className()}
    <#else>
from .properties.${s.fileName()} import ${s.className()} as Property${s.className()}
    </#if>
</#list>

# ${comment}
class ${className}(ServiceControlled):
    IID: int = ${iid}
    TYPE: str = "${serviceType}"

    def __init__(self, did: str):
        super().__init__(self.IID, ServiceType(string = self.TYPE))

<#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
</#list>

<#list properties as s>
    <#if s.className() != className>
        self.properties[${s.className()}.IID] = ${s.className()}(did, self.iid)
    <#else>
        self.properties[Property${s.className()}.IID] = Property${s.className()}(did, self.iid)
    </#if>
</#list>

<#list actions as s>
    <#if s.className() != className>
        self.actions[${s.className()}.IID] = ${s.className()}()
    <#else>
        self.actions[Action${s.className()}.IID] = Action${s.className()}()
    </#if>
</#list>

<#list events as s>
    <#if s.className() != className>
        self.events[${s.className()}.IID] = ${s.className()}(self.IID)
    <#else>
        self.events[Event${s.className()}.IID] = Event${s.className()}(self.IID)
    </#if>
</#list>

<#list properties as s>
    # ${s.comment()}
    <#if s.className() != className>
    def ${s.fileName()}(self) -> ${s.className()}:
        return self.properties[${s.className()}.IID] # type: ignore[no-any-return]
    <#else>
    def ${s.fileName()}(self) -> Property${s.className()}:
        return self.properties[Property${s.className()}.IID] # type: ignore[no-any-return]
    </#if>

</#list>

<#list actions as s>
    # ${s.comment()}
    <#if s.className() != className>
    def ${s.fileName()}(self) -> ${s.className()}:
        return self.actions[${s.className()}.IID] # type: ignore[no-any-return]
    <#else>
    def ${s.fileName()}(self) -> Action${s.className()}:
        return self.actions[Action${s.className()}.IID] # type: ignore[no-any-return]
    </#if>

</#list>

<#list events as s>
    # ${s.comment()}
    <#if s.className() != className>
    def ${s.fileName()}(self) -> ${s.className()}:
        return self.events[${s.className()}.IID] # type: ignore[no-any-return]
    <#else>
    def ${s.fileName()}(self) -> Event${s.className()}:
        return self.events[Event${s.className()}.IID] # type: ignore[no-any-return]
    </#if>

</#list>
