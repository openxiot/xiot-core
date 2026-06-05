package cn.geekcity.xiot.support.code.generator.python.device.controller.ftl;

import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractDeviceFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractServiceFtl;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Service;

import java.util.function.Supplier;

public class DeviceFtl extends AbstractDeviceFtl {

    public DeviceFtl(DeviceInstance instance, String relativePath, Supplier<String> parentPath) {
        super(instance, relativePath, parentPath);
    }

    @Override
    protected AbstractServiceFtl newServiceFtl(Service service, String relativePath, boolean repeatedConflict) {
        return new ServiceFtl(service, relativePath, getParentPath(), repeatedConflict);
    }
}
