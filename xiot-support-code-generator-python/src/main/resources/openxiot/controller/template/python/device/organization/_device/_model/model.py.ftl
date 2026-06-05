from ....device_mapping import register_device

from xiot_core.spec.typedef.definition.urn.device_type import DeviceType
from xiot_core.support.typedef.controller.device_controller import DeviceController

<#list services as s>
from .${s.folderName()}.${s.fileName()} import ${s.className()}
</#list>

# ${comment}
@register_device
class ${className}(DeviceController):
    TYPE: str = "${deviceType}"

    def __init__(self):
        super().__init__(DeviceType(string = self.TYPE))

<#list descriptions as d>
        self.description["${d.name()}"] = "${d.value()}"
</#list>

<#list services as s>
        self.services[${s.className()}.IID] = ${s.className()}()
</#list>

<#list services as s>
    # ${s.comment()}
    def ${s.fileName()}(self) -> ${s.className()}:
        return self.services[${s.className()}.IID] # type: ignore[no-any-return]

</#list>