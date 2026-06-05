package cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl.ftl;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractDeviceFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractServiceFtl;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Service;

public class DeviceFtl extends AbstractDeviceFtl {

    public DeviceFtl(DeviceInstance instance, String path) {
        super(instance, path);
    }

    @Override
    protected AbstractServiceFtl newServiceFtl(Service service, String folder, boolean repeatedConflict) {
        return new ServiceFtl(service, folder, repeatedConflict);
    }

}
