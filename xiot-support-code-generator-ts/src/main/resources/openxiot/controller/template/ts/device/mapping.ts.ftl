<#list classes as s>
import {${s.name()}} from "./${s.organization()}/${s.type()}/${s.model()}/${s.name()}";
</#list>

/**
 * TYPE -> 设备控制器类 的注册表（类似 python 的 device_mapping）
 */
export const DeviceMapping: Map<string, any> = new Map<string, any>();
<#list classes as s>
DeviceMapping.set(${s.name()}.TYPE, ${s.name()});
</#list>
