package cn.geekcity.xiot.support.codegen.ts.plugin.common;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.*;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.group.AbstractPropertyGroupFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.utils.FileUtils;
import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapper;
import freemarker.template.TemplateException;
import freemarker.template.Version;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public abstract class AbstractGenerator {

    protected static final String TS_FILE = ".ts";
    protected Configuration configuration;

    public AbstractGenerator(String ftlBasePackagePath) {
        Version version = new Version(2, 3, 28);
        this.configuration = new Configuration(version);
        this.configuration.setClassForTemplateLoading(this.getClass(), ftlBasePackagePath);
        this.configuration.setObjectWrapper(new DefaultObjectWrapper(version));
        this.configuration.setDefaultEncoding("UTF-8");
        this.configuration.setNumberFormat("computer");
    }

    protected String createFolder(Urn type, File root) throws IOException, TemplateException {
        // 1. 如果需要，创建组织目录
        FileUtils.mkdir(root.getPath(),
                type.organization().replaceAll("-", ""));

        // 2. 如果需要，创建设备类型目录
        FileUtils.mkdir(root.getPath(),
                type.organization().replaceAll("-",""),
                "_" + type.name().replaceAll("-", "").replaceAll("_", ""));

        // 3. 如果需要，创建设备型号目录
        File folder = FileUtils.mkdir(root.getPath(),
                type.organization().replaceAll("-",""),
                "_" + type.name().replaceAll("-", "").replaceAll("_", ""),
                "_" + type.model().replaceAll("-", "").replaceAll("_", ""));

        return folder.getPath().replaceAll("\\\\", "/");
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
        dataModel.put("javaFormat", f.tsFormat());
        dataModel.put("dataFormat", f.dataFormat());
        dataModel.put("writable", f.writable() ? "true" : "false");
        dataModel.put("readable", f.readable() ? "true" : "false");
        dataModel.put("notifiable", f.notifiable() ? "true" : "false");
        dataModel.put("argument", f.argument() ? "true" : "false");
        dataModel.put("scene", f.scene() ? "true" : "false");
        dataModel.put("timedWrite", f.timedWrite() ? "true" : "false");
        dataModel.put("accessWritable", (f.writable() && !f.timedWrite()) ? "true" : "false");
        dataModel.put("settable", f.writable());
        dataModel.put("gettable", f.readable());
        dataModel.put("constraintType", f.constraintType());
        dataModel.put("constraintValue", f.property().constraintValue());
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
        dataModel.put("argumentsAll", f.argumentsAll());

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


    protected Map<String, Object> createPropertyFtlDataModel(AbstractPropertyGroupFtl f) {
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("packageName", f.packageName());
        dataModel.put("className", f.className());
        dataModel.put("descriptions", f.descriptions());
        dataModel.put("comment", f.comment());
        dataModel.put("iid", f.iid());
        dataModel.put("propertyType", f.propertyType());
        dataModel.put("javaFormat", f.javaFormat());
        dataModel.put("dataFormat", f.dataFormat());
        dataModel.put("writable", f.writable() ? "true" : "false");
        dataModel.put("readable", f.readable() ? "true" : "false");
        dataModel.put("notifiable", f.notifiable() ? "true" : "false");
        dataModel.put("argument", f.argument() ? "true" : "false");
        dataModel.put("scene", f.scene() ? "true" : "false");
        dataModel.put("timedWrite", f.timedWrite() ? "true" : "false");
        dataModel.put("accessWritable", (f.writable() && !f.timedWrite()) ? "true" : "false");
        dataModel.put("settable", f.writable());
        dataModel.put("gettable", f.readable());
        dataModel.put("constraintType", f.constraintType());
        dataModel.put("constraintValue", f.property().constraintValue());
        dataModel.put("members", f.property().members());

        return dataModel;
    }
}
