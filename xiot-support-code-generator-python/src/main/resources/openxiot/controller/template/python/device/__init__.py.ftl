"""JD xIoT 设备类注册模块.

用于统一注册各类京东智能设备类到 device_mapping 中
"""

# 注册设备类到device_mapping中
<#list classes as s>
from .${s.organization()}.${s.type()}.${s.model()}.${s.fileName()} import ${s.name()}
</#list>

__all__ = [
<#list classes as s>
    "${s.name()}",
</#list>
]
