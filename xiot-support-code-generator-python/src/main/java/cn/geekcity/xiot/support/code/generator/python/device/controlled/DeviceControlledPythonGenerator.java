package cn.geekcity.xiot.support.code.generator.python.device.controlled;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.python.device.common.AbstractGenerator;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractActionFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractEventFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractServiceFtl;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.python.device.controlled.ftl.*;
import freemarker.template.TemplateException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class DeviceControlledPythonGenerator extends AbstractGenerator {

    private static final String PYTHON_FTL_BASE_PACKAGE_PATH = "/openxiot/controlled/template/python/device/#organization/_#device/_#model";
    private static final String PYTHON_FILE_EXT_NAME = ".py";

    public DeviceControlledPythonGenerator() {
        super(PYTHON_FTL_BASE_PACKAGE_PATH, PYTHON_FILE_EXT_NAME);
    }

    @Override
    protected DeviceClazz createFolder(Urn type) {
        // Only create directories, no device_mapping.py or __init__.py
        DeviceClazz clazz = new DeviceClazz(type);
        mkdir("Create org directory", clazz.organization());
        mkdir("Create type directory", clazz.organization(), clazz.type());
        mkdir("Create model directory", clazz.organization(), clazz.type(), clazz.model());
        return clazz;
    }

    public DeviceClazz createFiles(DeviceInstance instance) throws Exception {
        DeviceClazz clazz = createFolder(instance.type());
        return createDevice(instance, clazz);
    }

    private DeviceClazz createDevice(DeviceInstance instance, DeviceClazz clazz) throws IOException, TemplateException {
        DeviceFtl f = new DeviceFtl(instance, clazz.folder(), this::parentDir);
        Map<String, Object> dataModel = super.createDeviceFtlDataModel(f);

        configuration.getTemplate("#model" + fileExtName + ".ftl").process(dataModel, getWriter(clazz.folder(), f.className(), fileExtName));

        createServices(f.services(), clazz.folder());
//        createDeviceHandlerExample(f, folder);

        return clazz;
    }

//    private void createDeviceHandlerExample(DeviceFtl f, String folder) throws IOException, TemplateException {
//        Map<String, Object> dataModel = new HashMap<>();
//        dataModel.put("packageName", f.packageName());
//        dataModel.put("className", f.className());
//        dataModel.put("services", f.services());
//        dataModel.put("descriptions", f.descriptions());
//        dataModel.put("comment", f.comment());
//
//        configuration.getTemplate("#model.handler.java.ftl")
//            .process(dataModel, FileUtils.writer(folder, f.className() + "HandlerExample", JAVA_FILE));
//    }

    private void createServices(List<AbstractServiceFtl> services, String folder) throws IOException, TemplateException {
        for (AbstractServiceFtl s : services) {
            String serviceFolder = folder + "/" + s.folderName();
            createService((ServiceFtl) s, serviceFolder);
//            createServiceHandlerExample((ServiceFtl) s, serviceFolder);
        }
    }

    private void createService(ServiceFtl s, String folder) throws IOException, TemplateException {
        Map<String, Object> dataModel = super.createServiceFtlDataModel(s);

        configuration.getTemplate("_#service/#service" + fileExtName + ".ftl")
            .process(dataModel, getWriter(folder, s.className(), fileExtName));

        createProperties(s.properties(), folder);
        createActions(s.actions(), folder, s.propertiesPackageName());
        createEvents(s.events(), folder, s.propertiesPackageName());
    }

//    private void createServiceHandlerExample(ServiceFtl f, String folder) throws IOException, TemplateException {
//        Map<String, Object> dataModel = new HashMap<>();
//        dataModel.put("packageName", f.packageName());
//        dataModel.put("className", f.className());
//        dataModel.put("properties", f.properties());
//        dataModel.put("actions", f.actions());
//        dataModel.put("descriptions", f.descriptions());
//        dataModel.put("comment", f.comment());
//        dataModel.put("hasActions", f.actions().size() > 0);
//        dataModel.put("hasProperties", f.properties().size() > 0);
//
//
//        configuration.getTemplate("_#service/#service.handler.java.ftl")
//            .process(dataModel, FileUtils.writer(folder, f.className() + "HandlerExample", JAVA_FILE));
//    }

    private void createProperties(List<AbstractPropertyFtl> properties, String folder) throws IOException, TemplateException {
        for (AbstractPropertyFtl p : properties) {
            String propertiesFolder = folder + "/properties";
            createProperty(properties, (PropertyFtl) p, propertiesFolder);
        }
    }

    private void createProperty(List<AbstractPropertyFtl> serviceProperties, PropertyFtl p, String folder) throws IOException, TemplateException {
        Map<String, Object> dataModel = super.createPropertyFtlDataModel(p);
        Map<Integer, AbstractPropertyFtl> servicePropertiesMap = new HashMap<>();
        for (AbstractPropertyFtl sp : serviceProperties) {
            servicePropertiesMap.put(sp.iid(), sp);
        }

        List<AbstractPropertyFtl> properties = new ArrayList<>();
        for (Integer iid : p.property().members()) {
            properties.add(servicePropertiesMap.get(iid));
        }
        dataModel.put("memberProperties", properties);

        configuration.getTemplate("_#service/properties/#property" + fileExtName + ".ftl")
            .process(dataModel, getWriter(folder, p.className(), fileExtName));
    }

    private void createActions(List<AbstractActionFtl> actions, String folder, String propertiesPackageName) throws IOException, TemplateException {
        for (AbstractActionFtl a : actions) {
            String actionsFolder = folder + "/actions";
            createAction((ActionFtl) a, actionsFolder, propertiesPackageName);
        }
    }

    private void createAction(ActionFtl a, String folder, String propertiesPackageName) throws IOException, TemplateException {
        Map<String, Object> dataModel = super.createActionFtlDataModel(a, propertiesPackageName);
        dataModel.put("argumentsInForDefinition", a.argumentsInForDefinition());
        dataModel.put("argumentsOutForDefinition", a.argumentsOutForDefinition());
        dataModel.put("argumentsInForDefinitionComments", a.argumentsInForDefinitionComments());
        dataModel.put("argumentsOutForDefinitionComments", a.argumentsOutForDefinitionComments());
        dataModel.put("argumentsInForCall", a.argumentsInForCall());

        // 以下代码模仿自DeviceController，方便内部调用。
        dataModel.put("argumentsInForInvoke", a.argumentsInForInvoke());
        dataModel.put("argumentsInForInvokeComments", a.argumentsInForInvokeComments());

        configuration.getTemplate("_#service/actions/#action" + fileExtName + ".ftl")
            .process(dataModel, getWriter(folder, a.className(), fileExtName));
    }

    private void createEvents(List<AbstractEventFtl> events, String folder, String propertiesPackageName) throws IOException, TemplateException {
        for (AbstractEventFtl e : events) {
            String eventsFolder = folder + "/events";
            createEvent((EventFtl) e, eventsFolder, propertiesPackageName);
        }
    }

    private void createEvent(EventFtl e, String folder, String propertiesPackageName) throws IOException, TemplateException {
        Map<String, Object> dataModel = super.createEventFtlDataModel(e, propertiesPackageName);
        dataModel.put("argumentsInForDefinition", e.argumentsInForDefinition());
        dataModel.put("argumentsInForDefinitionComments", e.argumentsInForDefinitionComments());
        dataModel.put("argumentsInForCall", e.argumentsInForCall());

        configuration.getTemplate("_#service/events/#event" + fileExtName + ".ftl")
            .process(dataModel, getWriter(folder, e.className(), fileExtName));
    }
}
