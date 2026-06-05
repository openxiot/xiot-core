package cn.geekcity.xiot.support.codegen.vertx.plugin.controlled;

import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.java.device.controlled.DeviceControlledJavaGenerator;
import cn.geekcity.xiot.support.codegen.vertx.plugin.common.AbstractTask;
import cn.geekcity.xiot.support.codegen.vertx.plugin.controlled.impl.MyDeviceControlledJavaGenerator;

public class ForControlledTask extends AbstractTask {

    @Override
    public void generate() {
        System.out.println("========> generate device controlled classes for " + getProject().getName() + ":");

        super.generate();

        System.out.println("========> generate device controlled classes for " + getProject().getName() + " finished!");
    }

    @Override
    protected void generateClasses() throws Exception {
        String dest = rootPath + "/" + projectName + "/" + getGeneratedFolder();
        super.generateClasses(dest);
    }

    @Override
    protected DeviceClazz generateClass(DeviceInstance instance) throws Exception {
        try {
            DeviceControlledJavaGenerator generator = new MyDeviceControlledJavaGenerator(root, rootPath, projectName, outputMappingFile);
            return generator.createFiles(instance);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
