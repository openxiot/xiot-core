package cn.geekcity.xiot.support.code.generator.c.device.controlled;

import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.common.handler.FileHandler;
import cn.geekcity.xiot.support.code.generator.c.utils.CNaming;
import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapper;
import freemarker.template.Template;
import freemarker.template.Version;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/**
 * C 语言受控设备端（被控端）代码生成器。
 *
 * 生成产物：
 *  - iid/IID.h
 *  - definition/Product_&lt;org&gt;_&lt;model&gt;.c/.h
 *  - definition/S_&lt;siid&gt;_&lt;name&gt;/{S_&lt;siid&gt;_&lt;name&gt;.c/.h, properties/P_..., actions/A_..., events/E_...}
 *  - handler/{S_&lt;siid&gt;_&lt;name&gt;_doGet/doSet.c/.h, OnPropertyGet/OnPropertySet/OnActionInvoke.c/.h}
 *  - ProductCreate.c/.h
 *
 * 遵循 AGENTS.md C 规范（Allman 括号、if 必加花括号、有返回值必判）。
 * 依赖 tiny-spec（combination / maxLength / 字符串 unit / PropertyHandler listener）。
 */
public abstract class DeviceControlledCGenerator implements FileHandler {

    protected static final String FTL_BASE = "/openxiot/controlled/template/c";
    protected final Configuration configuration;

    public DeviceControlledCGenerator() {
        Version version = new Version(2, 3, 28);
        this.configuration = new Configuration(version);
        this.configuration.setClassForTemplateLoading(this.getClass(), FTL_BASE);
        this.configuration.setObjectWrapper(new DefaultObjectWrapper(version));
        this.configuration.setDefaultEncoding("UTF-8");
        this.configuration.setNumberFormat("computer");
    }

    // ====================================================================
    // 视图
    // ====================================================================
    public static class ServiceView {
        public Service service;
        public List<PropertyView> properties = new ArrayList<>();
        public List<ActionView> actions = new ArrayList<>();
        public List<EventView> events = new ArrayList<>();
        public Map<Integer, PropertyView> propertyByIid = new LinkedHashMap<>();

        public Service getService() {
            return service;
        }

        public List<PropertyView> getProperties() {
            return properties;
        }

        public List<ActionView> getActions() {
            return actions;
        }

        public List<EventView> getEvents() {
            return events;
        }

        public String id() {
            return CNaming.serviceId(service.iid(), service.type().name());
        }

        public String folderName() {
            return "S_" + service.iid() + "_" + CNaming.pascal(service.type().name());
        }

        public int iid() {
            return service.iid();
        }

        public String iidMacro() {
            return CNaming.serviceIid(service.iid(), service.type().name());
        }

        public String typeCode() {
            return CNaming.typeCode(service.type().value());
        }

        public String ns() {
            return service.type().ns();
        }

        public String comment() {
            return commentText(service.description().get("zh-CN"));
        }
    }

    public static class PropertyView {
        public Property<?> property;
        public ServiceView service;

        public Property<?> getProperty() {
            return property;
        }

        public ServiceView getService() {
            return service;
        }

        public String id() {
            return CNaming.propertyId(service.service.iid(), property.iid(), property.type().name());
        }

        public String name() {
            return CNaming.pascal(property.type().name());
        }

        public int iid() {
            return property.iid();
        }

        public String iidMacro() {
            return CNaming.propertyIid(service.service.iid(), property.iid(), property.type().name());
        }

        public String typeCode() {
            return CNaming.typeCode(property.type().value());
        }

        public String format() {
            return CNaming.format(property.format());
        }

        public String access() {
            return CNaming.access(property.writable(), property.readable(), property.notifiable());
        }

        public String unit() {
            return property.unit() == null ? "" : property.unit();
        }

        public boolean combination() {
            return cn.geekcity.xiot.spec.definition.property.data.DataFormat.COMBINATION == property.format();
        }

        public boolean stringKind() {
            return cn.geekcity.xiot.spec.definition.property.data.DataFormat.STRING == property.format();
        }

        public int maxLength() {
            Object cv = property.constraintValue();
            if (cv instanceof ValueLength) {
                return ((ValueLength) cv).maxLength() == null ? 0 : ((ValueLength) cv).maxLength();
            }
            return 0;
        }

        public String constraintType() {
            Object cv = property.constraintValue();
            if (cv == null) {
                return "";
            }
            if (cv instanceof ValueRange) {
                return "value-range";
            }
            if (cv instanceof ValueList) {
                return "value-list";
            }
            if (cv instanceof ValueLength) {
                return "value-length";
            }
            return "";
        }

        public String minValue() {
            Object cv = property.constraintValue();
            if (cv instanceof ValueRange) {
                return jsonValueExpr(((ValueRange) cv).minValue().rawValue());
            }
            return "";
        }

        public String maxValue() {
            Object cv = property.constraintValue();
            if (cv instanceof ValueRange) {
                return jsonValueExpr(((ValueRange) cv).maxValue().rawValue());
            }
            return "";
        }

        public String stepValue() {
            Object cv = property.constraintValue();
            if (cv instanceof ValueRange) {
                return jsonValueExpr(((ValueRange) cv).stepValue().rawValue());
            }
            return "";
        }

        public List<String> valueList() {
            Object cv = property.constraintValue();
            List<String> out = new ArrayList<>();
            if (cv instanceof ValueList) {
                for (cn.geekcity.xiot.spec.definition.property.ValueDefinition<?> vd : ((ValueList<?>) cv).values()) {
                    out.add(jsonValueExpr(vd.value().rawValue()));
                }
            }
            return out;
        }

        public String comment() {
            return commentText(property.description().get("zh-CN"));
        }

        /** 组合属性成员（同服务其余属性），按 members() 顺序。 */
        public List<PropertyView> memberProperties() {
            List<PropertyView> out = new ArrayList<>();
            for (Integer iid : property.members()) {
                PropertyView pv = service.propertyByIid.get(iid);
                if (pv != null) {
                    out.add(pv);
                }
            }
            return out;
        }
    }

    public static class ActionView {
        public Action action;
        public ServiceView service;

        public Action getAction() {
            return action;
        }

        public ServiceView getService() {
            return service;
        }

        public String id() {
            return CNaming.actionId(service.service.iid(), action.iid(), action.type().name());
        }

        public int iid() {
            return action.iid();
        }

        public String iidMacro() {
            return CNaming.actionIid(service.service.iid(), action.iid(), action.type().name());
        }

        public String typeCode() {
            return CNaming.typeCode(action.type().value());
        }

        public List<String> argumentInIds() {
            return argumentIds(action.in());
        }

        public List<String> argumentOutIds() {
            return argumentIds(action.out());
        }

        public String comment() {
            return commentText(action.description().get("zh-CN"));
        }

        private List<String> argumentIds(Map<Integer, Argument> args) {
            List<String> out = new ArrayList<>();
            for (Map.Entry<Integer, Argument> e : args.entrySet()) {
                PropertyView pv = service.propertyByIid.get(e.getKey());
                if (pv != null) {
                    out.add(pv.id());
                }
            }
            return out;
        }
    }

    public static class EventView {
        public Event event;
        public ServiceView service;

        public Event getEvent() {
            return event;
        }

        public ServiceView getService() {
            return service;
        }

        public String id() {
            return CNaming.eventId(service.service.iid(), event.iid(), event.type().name());
        }

        public int iid() {
            return event.iid();
        }

        public String iidMacro() {
            return CNaming.eventIid(service.service.iid(), event.iid(), event.type().name());
        }

        public String typeCode() {
            return CNaming.typeCode(event.type().value());
        }

        public String comment() {
            return commentText(event.description().get("zh-CN"));
        }
    }

    private static String commentText(String zh) {
        if (zh == null || zh.trim().isEmpty()) {
            return "";
        }
        return zh.trim();
    }

    /** 把一个 spec 值（Integer/Double/Float/Boolean/String）转成 C 表达式字面量（裸值）。 */
    private static String exprLiteral(Object raw) {
        if (raw == null) {
            return "0";
        }
        if (raw instanceof Integer || raw instanceof Long) {
            return raw.toString();
        }
        if (raw instanceof Float || raw instanceof Double) {
            return raw.toString() + "f";
        }
        if (raw instanceof Boolean) {
            return ((Boolean) raw) ? "true" : "false";
        }
        return "\"" + String.valueOf(raw) + "\"";
    }

    /** 把一个 spec 值转成 JsonValue_NewXxx(...) 构造表达式。 */
    private static String jsonValueExpr(Object raw) {
        if (raw == null) {
            return "JsonValue_NewInteger(0)";
        }
        if (raw instanceof Integer || raw instanceof Long) {
            return "JsonValue_NewInteger(" + raw.toString() + ")";
        }
        if (raw instanceof Float || raw instanceof Double) {
            return "JsonValue_NewFloat(" + raw.toString() + "f)";
        }
        if (raw instanceof Boolean) {
            return "JsonValue_NewBoolean(" + (((Boolean) raw) ? "true" : "false") + ")";
        }
        return "JsonValue_NewString(\"" + String.valueOf(raw) + "\")";
    }

    // ====================================================================
    // 顶层入口
    // ====================================================================
    public DeviceClazz createFiles(DeviceInstance instance) throws Exception {
        DeviceClazz clazz = new DeviceClazz(instance.type());

        List<DeviceControlledCGenerator.ServiceView> services = buildServices(instance);

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("productId", CNaming.productId(instance.type().organization(), instance.type().model()));
        root.put("productType", instance.type().toString());
        root.put("ns", instance.type().ns());
        root.put("model", instance.type().model());
        root.put("comment", commentText(instance.description().get("zh-CN")));
        root.put("services", services);

        String definitionFolder = "definition";
        String handlerFolder = "handler";
        root.put("definitionFolder", definitionFolder);
        root.put("handlerFolder", handlerFolder);

        // 1. IID.h
        render("iid/IID.h.ftl", "iid", "IID", ".h", root);

        // 2. definition/Product_<org>_<model>.h/.c
        render("definition/product.h.ftl", definitionFolder, (String) root.get("productId"), ".h", root);
        render("definition/product.c.ftl", definitionFolder, (String) root.get("productId"), ".c", root);

        // 3. 每个服务的 definition 与 handler
        for (ServiceView svc : services) {
            String svcFolder = definitionFolder + "/" + svc.id();
            Map<String, Object> sModel = new LinkedHashMap<>();
            sModel.put("svc", svc);
            sModel.put("productId", root.get("productId"));
            sModel.put("definitionFolder", definitionFolder);
            sModel.put("handlerFolder", handlerFolder);

            render("definition/service.h.ftl", svcFolder, svc.id(), ".h", sModel);
            render("definition/service.c.ftl", svcFolder, svc.id(), ".c", sModel);

            if (!svc.properties.isEmpty()) {
                String propsFolder = svcFolder + "/properties";
                for (PropertyView pv : svc.properties) {
                    Map<String, Object> pModel = new LinkedHashMap<>();
                    pModel.put("svc", svc);
                    pModel.put("pv", pv);
                    pModel.put("definitionFolder", definitionFolder);
                    render("definition/property.h.ftl", propsFolder, pv.id(), ".h", pModel);
                    render("definition/property.c.ftl", propsFolder, pv.id(), ".c", pModel);
                }
            }

            if (!svc.actions.isEmpty()) {
                String actFolder = svcFolder + "/actions";
                for (ActionView av : svc.actions) {
                    Map<String, Object> aModel = new LinkedHashMap<>();
                    aModel.put("svc", svc);
                    aModel.put("av", av);
                    render("definition/action.h.ftl", actFolder, av.id(), ".h", aModel);
                    render("definition/action.c.ftl", actFolder, av.id(), ".c", aModel);
                }
            }

            if (!svc.events.isEmpty()) {
                String evtFolder = svcFolder + "/events";
                for (EventView ev : svc.events) {
                    Map<String, Object> eModel = new LinkedHashMap<>();
                    eModel.put("svc", svc);
                    eModel.put("ev", ev);
                    render("definition/event.h.ftl", evtFolder, ev.id(), ".h", eModel);
                    render("definition/event.c.ftl", evtFolder, ev.id(), ".c", eModel);
                }
            }

            // handler
            Map<String, Object> hModel = new LinkedHashMap<>();
            hModel.put("svc", svc);
            hModel.put("productId", root.get("productId"));
            render("handler/doGet.h.ftl", handlerFolder, svc.id() + "_doGet", ".h", hModel);
            render("handler/doGet.c.ftl", handlerFolder, svc.id() + "_doGet", ".c", hModel);
            render("handler/doSet.h.ftl", handlerFolder, svc.id() + "_doSet", ".h", hModel);
            render("handler/doSet.c.ftl", handlerFolder, svc.id() + "_doSet", ".c", hModel);

            if (!svc.actions.isEmpty()) {
                render("handler/doInvoke.h.ftl", handlerFolder, svc.id() + "_doInvoke", ".h", hModel);
                render("handler/doInvoke.c.ftl", handlerFolder, svc.id() + "_doInvoke", ".c", hModel);
            }
        }

        // 4. handler/OnPropertyGet / OnPropertySet / OnActionInvoke
        render("handler/OnPropertyGet.h.ftl", handlerFolder, "OnPropertyGet", ".h", root);
        render("handler/OnPropertyGet.c.ftl", handlerFolder, "OnPropertyGet", ".c", root);
        render("handler/OnPropertySet.h.ftl", handlerFolder, "OnPropertySet", ".h", root);
        render("handler/OnPropertySet.c.ftl", handlerFolder, "OnPropertySet", ".c", root);
        render("handler/OnActionInvoke.h.ftl", handlerFolder, "OnActionInvoke", ".h", root);
        render("handler/OnActionInvoke.c.ftl", handlerFolder, "OnActionInvoke", ".c", root);

        // 5. ProductCreate.c/.h：serialNumber 透传（决策 9）
        Map<String, Object> pcModel = new LinkedHashMap<>();
        pcModel.put("productId", root.get("productId"));
        pcModel.put("comment", root.get("comment"));
        render("ProductCreate.h.ftl", "", "ProductCreate", ".h", pcModel);
        render("ProductCreate.c.ftl", "", "ProductCreate", ".c", pcModel);

        return clazz;
    }

    protected List<DeviceControlledCGenerator.ServiceView> buildServices(DeviceInstance instance) {
        List<DeviceControlledCGenerator.ServiceView> services = new ArrayList<>();
        for (Service s : instance.services().values()) {
            DeviceControlledCGenerator.ServiceView svc = new DeviceControlledCGenerator.ServiceView();
            svc.service = s;

            for (Property<?> p : s.properties().values()) {
                DeviceControlledCGenerator.PropertyView pv = new DeviceControlledCGenerator.PropertyView();
                pv.property = p;
                pv.service = svc;
                svc.properties.add(pv);
                svc.propertyByIid.put(p.iid(), pv);
            }
            for (Action a : s.actions().values()) {
                DeviceControlledCGenerator.ActionView av = new DeviceControlledCGenerator.ActionView();
                av.action = a;
                av.service = svc;
                svc.actions.add(av);
            }
            for (Event e : s.events().values()) {
                DeviceControlledCGenerator.EventView ev = new DeviceControlledCGenerator.EventView();
                ev.event = e;
                ev.service = svc;
                svc.events.add(ev);
            }
            services.add(svc);
        }
        return services;
    }

    protected void render(String template, String folder, String name, String ext, Map<String, Object> model)
            throws Exception {
        Template tpl = configuration.getTemplate(template);
        StringWriter sw = new StringWriter();
        tpl.process(model, sw);
        write(folder, name, ext, sw.toString());
    }
}