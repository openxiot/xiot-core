package cn.geekcity.xiot.support.code.generator.python.device.controller;

import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.python.device.common.AbstractGenerator;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractActionFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractEventFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractServiceFtl;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.python.device.controller.ftl.*;
import freemarker.template.TemplateException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class DeviceControllerPythonGenerator extends AbstractGenerator {

    private static final String PYTHON_FTL_BASE_PACKAGE_PATH = "/openxiot/controller/template/python/device";
    private static final String PYTHON_FILE_EXT_NAME = ".py";

    public DeviceControllerPythonGenerator() {
        super(PYTHON_FTL_BASE_PACKAGE_PATH, PYTHON_FILE_EXT_NAME);
    }

    public List<DeviceClazz> createFiles(List<DeviceInstance> instances) throws Exception {
        List<DeviceClazz> list = new ArrayList<>();

        for (DeviceInstance instance : instances) {
            list.add(createFiles(instance));
        }

        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("classes", list);

        configuration.getTemplate("__init__.py.ftl")
                .process(dataModel, getWriter("", "__init__", fileExtName));

        return list;
    }

    public void createMappingFile(List<DeviceClazz> classes) throws Exception {
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("classes", classes);

        configuration.getTemplate("__init__.py.ftl")
                .process(dataModel, getWriter("", "__init__", fileExtName));
    }

    public DeviceClazz createFiles(DeviceInstance instance) throws Exception {
        DeviceClazz clazz = createFolder(instance.type());
        return createDevice(instance, clazz);
    }

    protected DeviceClazz createDevice(DeviceInstance instance, DeviceClazz clazz) throws IOException, TemplateException {
        DeviceFtl f = new DeviceFtl(instance, clazz.folder(), this::parentDir);
        Map<String, Object> dataModel = super.createDeviceFtlDataModel(f);

        configuration.getTemplate("organization/_device/_model/__init__.py.ftl")
                .process(dataModel, getWriter(clazz.folder(), "__init__", fileExtName));

        configuration.getTemplate("organization/_device/_model/model" + fileExtName + ".ftl")
                .process(dataModel, getWriter(clazz.folder(), f.fileName(), fileExtName));

        createServices(f.services(), clazz.folder());

//        return f.packageName() + "." + f.className();
        return clazz;
    }

    private void createServices(List<AbstractServiceFtl> services, String folder) throws IOException, TemplateException {
        for (AbstractServiceFtl s : services) {
            String serviceFolder = folder + "/" + s.folderName();
            createService((ServiceFtl) s, serviceFolder);
        }
    }

    protected void createService(ServiceFtl s, String folder) throws IOException, TemplateException {
        Map<String, Object> dataModel = super.createServiceFtlDataModel(s);

        configuration.getTemplate("organization/_device/_model/_service/__init__.py.ftl")
                .process(dataModel, getWriter(folder, "__init__", fileExtName));

        configuration.getTemplate("organization/_device/_model/_service/service" + fileExtName + ".ftl")
                .process(dataModel, getWriter(folder, s.fileName(), fileExtName));

        createProperties(s.properties(), folder);
        createActions(s.actions(), folder, s.propertiesPackageName());
        createEvents(s.events(), folder, s.propertiesPackageName());
    }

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

        configuration.getTemplate("organization/_device/_model/_service/properties/__init__.py.ftl")
                .process(dataModel, getWriter(folder, "__init__", fileExtName));

        configuration.getTemplate("organization/_device/_model/_service/properties/property" + fileExtName + ".ftl")
                .process(dataModel, getWriter(folder, p.fileName(), fileExtName));
    }

    private void createActions(List<AbstractActionFtl> actions, String folder, String propertiesPackageName) throws IOException, TemplateException {
        for (AbstractActionFtl a : actions) {
            String actionsFolder = folder + "/actions";
            createAction((ActionFtl) a, actionsFolder, propertiesPackageName);
        }
    }

    private void createAction(ActionFtl a, String folder, String propertiesPackageName) throws IOException, TemplateException {
        Map<String, Object> dataModel = super.createActionFtlDataModel(a, propertiesPackageName);
        dataModel.put("argumentsInForInvoke", a.argumentsInForInvoke());
        dataModel.put("argumentsInForInvokeComments", a.argumentsInForInvokeComments());

        configuration.getTemplate("organization/_device/_model/_service/actions/__init__.py.ftl")
                .process(dataModel, getWriter(folder, "__init__", fileExtName));

        configuration.getTemplate("organization/_device/_model/_service/actions/action" + fileExtName + ".ftl")
                .process(dataModel, getWriter(folder, a.fileName(), fileExtName));
    }

    private void createEvents(List<AbstractEventFtl> events, String folder, String propertiesPackageName) throws IOException, TemplateException {
        for (AbstractEventFtl e : events) {
            String eventsFolder = folder + "/events";
            createEvent((EventFtl) e, eventsFolder, propertiesPackageName);
        }
    }

    private void createEvent(EventFtl e, String folder, String propertiesPackageName) throws IOException, TemplateException {
        Map<String, Object> dataModel = super.createEventFtlDataModel(e, propertiesPackageName);
        dataModel.put("argumentsInForEvent", e.argumentsInForEvent());

        configuration.getTemplate("organization/_device/_model/_service/events/__init__.py.ftl")
                .process(dataModel, getWriter(folder, "__init__", fileExtName));

        configuration.getTemplate("organization/_device/_model/_service/events/event" + fileExtName + ".ftl")
                .process(dataModel, getWriter(folder, e.fileName(), fileExtName));
    }
}
