from xiot_core.spec.typedef.definition.urn.service_type import ServiceType
from xiot_core.support.typedef.controller.service_controller import ServiceController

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
class ${className}(ServiceController):
    IID: int = ${iid}
    TYPE: str = "${serviceType}"

    def __init__(self):
        super().__init__(self.IID, ServiceType(string = self.TYPE))

<#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
</#list>

<#list properties as s>
    <#if s.className() != className>
        self.properties[${s.className()}.IID] = ${s.className()}()
    <#else>
        <#-- Property Class Name == Service Class Name -->
        self.properties[Property${s.className()}.IID] = Property${s.className()}()
    </#if>
</#list>

<#list actions as s>
    <#if s.className() != className>
        self.actions[${s.className()}.IID] = ${s.className()}()
    <#else>
        <#-- Action Class Name == Service Class Name -->
        self.actions[Action${s.className()}.IID] = Action${s.className()}()
    </#if>
</#list>

<#list events as s>
    <#if s.className() != className>
        self.events[${s.className()}.IID] = ${s.className()}()
    <#else>
        <#-- Event Class Name == Service Class Name -->
        self.events[Event${s.className()}.IID] = Event${s.className()}()
    </#if>
</#list>

<#list properties as s>
    # ${s.comment()}
    <#if s.className() != className>
    def ${s.fileName()}(self) -> ${s.className()}:
        return self.properties[${s.className()}.IID] # type: ignore[no-any-return]
    <#else>
    <#-- Property Class Name == Service Class Name -->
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
    <#-- Action Class Name == Service Class Name -->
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
    <#-- Event Class Name == Service Class Name -->
    def ${s.fileName()}(self) -> Event${s.className()}:
        return self.events[Event${s.className()}.IID] # type: ignore[no-any-return]
    </#if>

</#list>