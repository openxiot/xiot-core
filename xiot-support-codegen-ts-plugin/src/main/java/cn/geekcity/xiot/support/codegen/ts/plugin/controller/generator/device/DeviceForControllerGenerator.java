package cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device;

import cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl.DeviceForControllerGeneratorImpl;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import freemarker.template.TemplateException;

import java.io.File;
import java.io.IOException;

public interface DeviceForControllerGenerator {

    static DeviceForControllerGenerator getImpl() {
        return new DeviceForControllerGeneratorImpl("/xiot/controller/template/ts/device/#organization/_#device/_#model");
    }

    String create(DeviceInstance instance, File root) throws IOException, TemplateException;
}