from xiot_core.spec.typedef.definition.urn.device_type import DeviceType
from xiot_core.support.typedef.controlled.device_controlled import DeviceControlled

<#list services as s>
from .${s.folderName()}.${s.fileName()} import ${s.className()}
</#list>

# ${comment}
class ${className}(DeviceControlled):
    TYPE: str = "${deviceType}"

    def __init__(self, did: str):
        super().__init__(DeviceType(string = self.TYPE))

<#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
</#list>

<#list services as s>
        self.services[${s.className()}.IID] = ${s.className()}(did)
</#list>

<#list services as s>
    # ${s.comment()}
    def ${s.fileName()}(self) -> ${s.className()}:
        return self.services[${s.className()}.IID] # type: ignore[no-any-return]

</#list>
