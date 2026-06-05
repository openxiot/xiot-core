package cn.geekcity.xiot.support.codegen.vertx.plugin.controller;

import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.java.device.controller.DeviceControllerJavaGenerator;
import cn.geekcity.xiot.support.codegen.vertx.plugin.common.AbstractTask;
import cn.geekcity.xiot.support.codegen.vertx.plugin.common.utils.FileUtils;
import cn.geekcity.xiot.support.codegen.vertx.plugin.controller.impl.MyDeviceControllerJavaGenerator;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.io.IOException;
import java.io.Writer;
import java.util.Map;

public class ForControllerTask extends AbstractTask {

    @Override
    public void generate() {
        System.out.println("========> generate device controller classes for " + getProject().getName() + ":");

        super.generate();

        System.out.println("========> generate device controller classes for " + getProject().getName() + " finished!");
    }

    @Override
    protected void generateClasses() throws Exception {
        String dest = rootPath + "/" + projectName + "/" + getGeneratedFolder();

        Map<String, String> classes = super.generateClasses(dest);

        generateConfig(classes);
    }

    @Override
    protected DeviceClazz generateClass(DeviceInstance instance) throws Exception {
        DeviceControllerJavaGenerator generator = new MyDeviceControllerJavaGenerator(root, rootPath, projectName, outputMappingFile);
        return generator.createFiles(instance);
    }

    private void generateConfig(Map<String, String> classes) throws IOException {
        JsonArray array = new JsonArray();
        classes.forEach((x, y) -> array.add(new JsonObject().put("type", x).put("class", y)));

        JsonObject o = new JsonObject()
                .put("version", "1.0.0")
                .put("list", array);

        Writer writer = FileUtils.writer(rootPath + "/" + projectName, getOutputMappingFile());
        writer.write(o.encodePrettily());
        writer.close();;
    }
}
