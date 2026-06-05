package cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.AbstractGenerator;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractActionFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractEventFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractServiceFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.utils.FileUtils;
import cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.DeviceForControllerGenerator;
import cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl.ftl.*;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import freemarker.template.TemplateException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeviceForControllerGeneratorImpl extends AbstractGenerator implements DeviceForControllerGenerator {

    public DeviceForControllerGeneratorImpl(String ftlBasePackagePath) {
        super(ftlBasePackagePath);
    }

    @Override
    public String create(DeviceInstance instance, File root) throws IOException, TemplateException {
        String folder = createFolder(instance.type(), root);
        return createDevice(instance, folder);
    }

    protected String createDevice(DeviceInstance instance, String folder) throws IOException, TemplateException {
        DeviceFtl f = new DeviceFtl(instance, folder);
        Map<String, Object> dataModel = super.createDeviceFtlDataModel(f);

        configuration.getTemplate("#model.ts.ftl")
            .process(dataModel, FileUtils.writer(folder, f.className(), TS_FILE));

        createServices(f.services(), folder);

        return f.packageName() + "." + f.className();
    }

    private void createServices(List<AbstractServiceFtl> services, String folder) throws IOException, TemplateException {
        for (AbstractServiceFtl s : services) {
            String serviceFolder = folder + "/" + s.folderName();
            createService((ServiceFtl) s, serviceFolder);
        }
    }

    protected void createService(ServiceFtl s, String folder) throws IOException, TemplateException {
        Map<String, Object> dataModel = super.createServiceFtlDataModel(s);

        configuration.getTemplate("_#service/#service.ts.ftl")
            .process(dataModel, FileUtils.writer(folder, s.className(), TS_FILE));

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


        configuration.getTemplate("_#service/properties/#property.ts.ftl")
            .process(dataModel, FileUtils.writer(folder, p.className(), TS_FILE));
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

        configuration.getTemplate("_#service/actions/#action.ts.ftl")
            .process(dataModel, FileUtils.writer(folder, a.className(), TS_FILE));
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

        configuration.getTemplate("_#service/events/#event.ts.ftl")
            .process(dataModel, FileUtils.writer(folder, e.className(), TS_FILE));
    }
}
