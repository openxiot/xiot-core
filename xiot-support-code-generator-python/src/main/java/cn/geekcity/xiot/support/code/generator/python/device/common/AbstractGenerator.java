package cn.geekcity.xiot.support.code.generator.python.device.common;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.common.handler.FileHandler;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.*;
import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapper;
import freemarker.template.TemplateException;
import freemarker.template.Version;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.HashMap;
import java.util.Map;

public abstract class AbstractGenerator implements FileHandler {

    protected final String fileExtName;
    protected Configuration configuration;

    public AbstractGenerator(String ftlBasePackagePath, String fileExtName) {
        this.fileExtName = fileExtName;
        Version version = new Version(2, 3, 28);
        this.configuration = new Configuration(version);
        this.configuration.setClassForTemplateLoading(this.getClass(), ftlBasePackagePath);
        this.configuration.setObjectWrapper(new DefaultObjectWrapper(version));
        this.configuration.setDefaultEncoding("UTF-8");
        this.configuration.setNumberFormat("computer");
    }

    protected DeviceClazz createFolder(Urn type) throws IOException, TemplateException {
        DeviceClazz clazz = new DeviceClazz(type);

        // 0. 创建映射文件
        configuration.getTemplate("device_mapping.py.ftl")
                .process(new HashMap<>(), getWriter("", "device_mapping", fileExtName));

        // 1. 如果需要，创建组织目录
        mkdir("如果需要，创建组织目录", clazz.organization());
        configuration.getTemplate("organization/__init__.py.ftl")
                .process(new HashMap<>(), getWriter(clazz.organization(), "__init__", fileExtName));

        // 2. 如果需要，创建设备类型目录
        mkdir("如果需要，创建设备类型目录", clazz.organization(), clazz.type());
        configuration.getTemplate("organization/_device/__init__.py.ftl")
                .process(new HashMap<>(), getWriter(clazz.organization() + "/" + clazz.type(), "__init__", fileExtName));

        // 3. 如果需要，创建设备型号目录
        mkdir("如果需要，创建设备型号目录", clazz.organization(), clazz.type(), clazz.model());
        configuration.getTemplate("organization/_device/_model/__init__.py.ftl")
                .process(new HashMap<>(), getWriter(clazz.folder(), "__init__", fileExtName));

        return clazz;
    }

    protected Map<String, Object> createDeviceFtlDataModel(AbstractDeviceFtl f) {

        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("packageName", f.packageName());
        dataModel.put("className", f.className());
        dataModel.put("deviceType", f.deviceType());
        dataModel.put("services", f.services());
        dataModel.put("descriptions", f.descriptions());
        dataModel.put("comment", f.comment());

        return dataModel;
    }

    protected Map<String, Object> createServiceFtlDataModel(AbstractServiceFtl f) {
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("packageName", f.packageName());
        dataModel.put("className", f.className());
        dataModel.put("iid", f.iid());
        dataModel.put("serviceType", f.serviceType());
        dataModel.put("properties", f.properties());
        dataModel.put("actions", f.actions());
        dataModel.put("events", f.events());
        dataModel.put("descriptions", f.descriptions());
        dataModel.put("comment", f.comment());
        dataModel.put("hasActions", !f.actions().isEmpty());
        dataModel.put("hasEvents", !f.events().isEmpty());
        dataModel.put("hasProperties", !f.properties().isEmpty());

        return dataModel;
    }

    protected Map<String, Object> createPropertyFtlDataModel(AbstractPropertyFtl f) {
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("packageName", f.packageName());
        dataModel.put("className", f.className());
        dataModel.put("descriptions", f.descriptions());
        dataModel.put("comment", f.comment());
        dataModel.put("iid", f.iid());
        dataModel.put("propertyType", f.propertyType());
        dataModel.put("pythonFormat", f.pythonFormat());
        dataModel.put("dataFormat", f.dataFormat());
        dataModel.put("writable", f.writable() ? "True" : "False");
        dataModel.put("readable", f.readable() ? "True" : "False");
        dataModel.put("notifiable", f.notifiable() ? "True" : "False");
        dataModel.put("argument", f.argument() ? "True" : "False");
        dataModel.put("scene", f.scene() ? "True" : "False");
        dataModel.put("timedWrite", f.timedWrite() ? "True" : "False");
        dataModel.put("accessWritable", (f.writable() && !f.timedWrite()) ? "True" : "False");
        dataModel.put("settable", f.writable());
        dataModel.put("gettable", f.readable());
        dataModel.put("constraintType", f.constraintType());
        dataModel.put("constraintValue", f.property().constraintValue());
        dataModel.put("valueListLiterals", f.valueListLiterals());
        dataModel.put("members", f.property().members());

        if (f.hasDefaultValue()) {
            dataModel.put("hasDefaultValue", "true");
            dataModel.put("defaultValue", f.defaultValue());
        } else {
            dataModel.put("hasDefaultValue", "false");
        }

        return dataModel;
    }

    protected Map<String ,Object> createActionFtlDataModel(AbstractActionFtl f, String propertiesPackageName) {
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("packageName", f.packageName());
        dataModel.put("propertiesPackageName", propertiesPackageName);
        dataModel.put("className", f.className());
        dataModel.put("descriptions", f.descriptions());
        dataModel.put("comment", f.comment());
        dataModel.put("iid", f.iid());
        dataModel.put("actionType", f.actionType());
        dataModel.put("hasArguments", (!f.argumentsIn().isEmpty() || !f.argumentsOut().isEmpty()));
        dataModel.put("hasArgumentsIn", !f.argumentsIn().isEmpty());
        dataModel.put("hasArgumentsOut", !f.argumentsOut().isEmpty());
        dataModel.put("argumentsIn", f.argumentsIn());
        dataModel.put("argumentsOut", f.argumentsOut());

        return dataModel;
    }

    protected Map<String, Object> createEventFtlDataModel(AbstractEventFtl f, String propertiesPackageName) {
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("packageName", f.packageName());
        dataModel.put("propertiesPackageName", propertiesPackageName);
        dataModel.put("className", f.className());
        dataModel.put("descriptions", f.descriptions());
        dataModel.put("comment", f.comment());
        dataModel.put("iid", f.iid());
        dataModel.put("eventType", f.eventType());
        dataModel.put("hasArguments", !f.arguments().isEmpty());
        dataModel.put("arguments", f.arguments());
        dataModel.put("observer", f.observer());

        return dataModel;
    }

//    protected Map<String, Object> createPropertyFtlDataModel(AbstractPropertyGroupFtl f) {
//        Map<String, Object> dataModel = new HashMap<>();
//        dataModel.put("packageName", f.packageName());
//        dataModel.put("className", f.className());
//        dataModel.put("descriptions", f.descriptions());
//        dataModel.put("comment", f.comment());
//        dataModel.put("iid", f.iid());
//        dataModel.put("propertyType", f.propertyType());
//        dataModel.put("javaFormat", f.javaFormat());
//        dataModel.put("dataFormat", f.dataFormat());
//        dataModel.put("writable", Boolean.toString(f.writable()));
//        dataModel.put("readable", Boolean.toString(f.readable()));
//        dataModel.put("notifiable", Boolean.toString(f.notifiable()));
//        dataModel.put("settable", f.writable());
//        dataModel.put("gettable", f.readable());
//        dataModel.put("constraintType", f.constraintType());
//        dataModel.put("constraintValue", f.property().constraintValue());
//        dataModel.put("members", f.property().members());
//
//        return dataModel;
//    }

    protected Writer getWriter(String folder, String name, String ext) {
        return new StringWriter() {
            @Override
            public void flush() {
                AbstractGenerator.this.write(folder, name, ext, this.toString());
            }
        };
    }
}
