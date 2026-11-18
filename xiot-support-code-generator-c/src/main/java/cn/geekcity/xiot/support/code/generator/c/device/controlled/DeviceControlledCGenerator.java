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
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
            return commentText(desc(service.description()));
        }
    }

    public static class PropertyView {
        public Property<?> property;
        public ServiceView service;
        public boolean combinationMember = false;   /* 该属性是某组合属性的成员（含传递） */

        public boolean getCombinationMember() {
            return combinationMember;
        }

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
            return commentText(desc(property.description()));
        }

        // ============ product_impl 接口 ============

        /**
         * get_{siid}_{piid}_{PropName}
         *
         * @return product_impl 的 getter 函数名
         */
        public String implGetterId() {
            return "get_" + service.service.iid() + "_" + property.iid() + "_" + CNaming.pascal(property.type().name());
        }

        /**
         * set_{siid}_{piid}_{PropName}
         *
         * @return product_impl 的 setter 函数名
         */
        public String implSetterId() {
            return "set_" + service.service.iid() + "_" + property.iid() + "_" + CNaming.pascal(property.type().name());
        }

        /**
         * impl 接口用的 C 值类型。
         *
         * @return 对应的 C 类型字符串
         */
        public String implType() {
            switch (property.format()) {
                case BOOL:
                    return "bool";
                case STRING:
                case HEX:
                case TLV8:
                    return "const char *";
                case FLOAT:
                    return "float";
                case UINT8:
                    return "uint8_t";
                case UINT16:
                    return "uint16_t";
                case UINT32:
                    return "uint32_t";
                case INT8:
                    return "int8_t";
                case INT16:
                    return "int16_t";
                case INT32:
                    return "int32_t";
                case INT64:
                    return "int64_t";
                default:
                    return "bool";
            }
        }

        /**
         * doGet 里把 getter 返回值包成 JsonValue 的完整表达式。
         *
         * @return 形如 {@code JsonValue_NewXxx(...)} 的表达式
         */
        public String getValueExpr() {
            return wrapValueExpr(implGetterId() + "()");
        }

        /**
         * doSet 里从 {@code o->value} 取原始值的表达式，作为 setter 实参。
         *
         * @return 形如 {@code set_x_y_Z(xxx)} 的表达式
         */
        public String setValueArgExpr() {
            return implSetterId() + "(" + extractValueExpr("o->value") + ")";
        }

        /**
         * 从指定 JsonValue* 表达式取出原始值。
         *
         * @param valueRef JsonValue 指针表达式，如 {@code o->value}
         * @return 取出原始值的表达式
         */
        public String extractValueExpr(String valueRef) {
            switch (property.format()) {
                case BOOL:
                    return valueRef + "->data.boolean->value";
                case STRING:
                case HEX:
                case TLV8:
                    return "JsonString_GetValue(" + valueRef + "->data.string)";
                case FLOAT:
                    return "JsonNumber_GetFloat(" + valueRef + "->data.number)";
                default:
                    return "JsonNumber_GetInteger(" + valueRef + "->data.number)";
            }
        }

        /** 属性是否为字符串类（结果结构中对应 owned 的 char * 成员）。
         *
         * @return true 表示字符串类属性
         */
        public boolean isResultString() {
            switch (property.format()) {
                case STRING:
                case HEX:
                case TLV8:
                    return true;
                default:
                    return false;
            }
        }

        /** 结果结构成员类型：字符串类用 owned 的 char *，数值用其值类型。
         *
         * @return 结果结构成员类型
         */
        public String resultType() {
            return isResultString() ? "char *" : implType();
        }

        /** 结果结构成员名：取属性类型名并转为 snake_case（如 {@code slave-id -> slave_id}）。
         *
         * @return 结果结构成员名
         */
        public String resultMemberName() {
            String n = property.type().name();
            return (n != null && !n.isEmpty()) ? n.replace('-', '_') : ("arg" + iid());
        }

        /**
         * 把原始值表达式包成 JsonValue_NewXxx(...) 。
         *
         * @param valueExpr 原始值表达式
         * @return 包装后的表达式
         */
        public String wrapValueExpr(String valueExpr) {
            switch (property.format()) {
                case BOOL:
                    return "JsonValue_NewBoolean(" + valueExpr + ")";
                case STRING:
                case HEX:
                case TLV8:
                    return "JsonValue_NewString(" + valueExpr + ")";
                case FLOAT:
                    return "JsonValue_NewFloat(" + valueExpr + ")";
                default:
                    return "JsonValue_NewInteger(" + valueExpr + ")";
            }
        }

        /**
         * 组合属性成员（同服务其余属性），按 members() 顺序。
         *
         * @return 组合成员属性列表
         */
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

        /**
         * 组合属性的叶成员（递归展开嵌套组合），即真正携带值读取/写入的非组合属性。
         * 供 doGet/doSet 组装组合值。
         *
         * @return 叶成员属性列表（子组合已递归展开）
         */
        public List<PropertyView> leafMembers() {
            List<PropertyView> out = new ArrayList<>();
            for (Integer iid : property.members()) {
                PropertyView pv = service.propertyByIid.get(iid);
                if (pv == null) {
                    continue;
                }
                if (pv.combination()) {
                    out.addAll(pv.leafMembers());
                } else {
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

        // ============ product_impl 接口（invoke） ============

        public String implInvokeId() {
            return "invoke_" + service.service.iid() + "_" + action.iid() + "_" + CNaming.pascal(action.type().name());
        }

        public List<PropertyView> inArgProps() {
            return argProps(action.in());
        }

        public List<PropertyView> outArgProps() {
            return argProps(action.out());
        }

        /** 动作是否有 out 参数（有则返回结果结构，无则返回 void）。
         *
         * @return true 表示动作含有 out 参数
         */
        public boolean hasOut() {
            return !outArgProps().isEmpty();
        }

        /** 结果结构类型名，如 Result_2_1_AddFieldDevice。
         *
         * @return 结果结构类型名
         */
        public String implResultId() {
            return "Result_" + service.service.iid() + "_" + action.iid() + "_" + CNaming.pascal(action.type().name());
        }

        /**
         * invoke 调用实参（仅 in，传 doInvoke 的局部变量 in_0/in_1/...）。
         *
         * @return 逗号分隔的实参列表
         */
        public String invokeCallArgs() {
            StringBuilder sb = new StringBuilder();
            List<PropertyView> in = inArgProps();
            for (int i = 0; i < in.size(); i++) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append("in_").append(i);
            }
            return sb.toString();
        }

        /**
         * invoke 声明参数列表：仅 in，参数名取自对应属性类型名（如 {@code slave-id -> slave_id}）。
         * out 已移入返回的结果结构。
         *
         * @return 逗号分隔的形参声明列表
         */
        public String invokeArgsDecl() {
            StringBuilder sb = new StringBuilder();
            Set<String> used = new HashSet<>();
            List<PropertyView> in = inArgProps();
            for (int i = 0; i < in.size(); i++) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                String name = invokeParamName(in.get(i), i, used);
                sb.append(in.get(i).implType()).append(" ").append(name);
            }
            return sb.toString();
        }

        /** 由属性类型名（如 slave-id）推导形参名（slave_id）；与其 in 内同名则加后缀避免重复 */
        private String invokeParamName(PropertyView pv, int index, Set<String> used) {
            String urnName = pv.getProperty().type().name();
            String base = (urnName != null && !urnName.isEmpty()) ? urnName.replace('-', '_') : ("arg" + index);
            String name = base;
            int k = 2;
            while (used.contains(name)) {
                name = base + "_" + k++;
            }
            used.add(name);
            return name;
        }

        private List<PropertyView> argProps(Map<Integer, Argument> args) {
            List<PropertyView> out = new ArrayList<>();
            for (Map.Entry<Integer, Argument> e : args.entrySet()) {
                PropertyView pv = service.propertyByIid.get(e.getKey());
                if (pv != null) {
                    out.add(pv);
                }
            }
            return out;
        }

        public List<String> argumentOutIds() {
            return argumentIds(action.out());
        }

        public String comment() {
            return commentText(desc(action.description()));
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
            return commentText(desc(event.description()));
        }

        // ============ 事件通知（impl/event_occurred.*） ============

        /**
         * 事件输出参数（按 piid 升序解析为同服务属性，缺失则跳过；对齐手写样例 2,3,4,5,6）。
         *
         * @return 事件输出参数属性列表（按 piid 升序）
         */
        public List<PropertyView> args() {
            List<PropertyView> out = new ArrayList<>();
            List<Integer> piids = new ArrayList<>(event.arguments().keySet());
            Collections.sort(piids);
            for (Integer piid : piids) {
                PropertyView pv = service.propertyByIid.get(piid);
                if (pv != null) {
                    out.add(pv);
                }
            }
            return out;
        }

        /**
         * 通知函数名：event_{siid}_{eiid}_{snake(typeName)}，如 event_5_2_upgrade_progress_changed。
         *
         * @return 通知函数名
         */
        public String notifyId() {
            return "event_" + service.service.iid() + "_" + event.iid() + "_" + CNaming.snake(event.type().name());
        }

        /**
         * 事件参数形参名（按 args() 顺序，重名加 _2/_3 后缀；空类型名回退 arg{piid}）。
         *
         * @param index 参数序号（0-based，对齐 args() 顺序）
         * @return 第 index 个参数的形参名
         */
        public String argName(int index) {
            return argNames().get(index);
        }

        /**
         * 第 index 个参数的 wire 值表达式：按 format 落 JsonArray_AddInteger/AddFloat/AddBoolean/AddString。
         * 注意：值加到本参数的 values 数组（JsonArray *），不是外层 arg 对象（JsonObject *）。
         *
         * @param index 参数序号（0-based，对齐 args() 顺序）
         * @return 形如 {@code JsonArray_AddXxx(values, name)} 的表达式
         */
        public String addValueExpr(int index) {
            PropertyView pv = args().get(index);
            String name = argName(index);
            switch (pv.property.format()) {
                case BOOL:
                    return "JsonArray_AddBoolean(values, " + name + ")";
                case STRING:
                case HEX:
                case TLV8:
                    return "JsonArray_AddString(values, " + name + ")";
                case FLOAT:
                    return "JsonArray_AddFloat(values, " + name + ")";
                default:
                    return "JsonArray_AddInteger(values, (int32_t)" + name + ")";
            }
        }

        private List<String> argNames() {
            List<String> used = new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (PropertyView pv : args()) {
                String urnName = pv.getProperty().type().name();
                String base = (urnName != null && !urnName.isEmpty()) ? CNaming.snake(urnName) : ("arg" + pv.iid());
                String name = base;
                int k = 2;
                while (used.contains(name)) {
                    name = base + "_" + k++;
                }
                used.add(name);
                names.add(name);
            }
            return names;
        }
    }

    private static String commentText(String zh) {
        if (zh == null || zh.trim().isEmpty()) {
            return "";
        }
        return zh.trim();
    }

    /** 取描述的 zh-CN，缺失回退 en-US。 */
    private static String desc(Map<String, String> description) {
        if (description == null) {
            return null;
        }
        String zh = description.get("zh-CN");
        if (zh == null || zh.trim().isEmpty()) {
            zh = description.get("en-US");
        }
        return zh;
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
        root.put("comment", commentText(desc(instance.description())));
        root.put("services", services);

        String implFolder = "impl";
        String productFolder = "product";
        String definitionFolder = productFolder + "/definition";
        String handlerFolder = productFolder + "/handler";
        root.put("implFolder", implFolder);
        root.put("definitionFolder", definitionFolder);
        root.put("handlerFolder", handlerFolder);

        // 0. impl/product_impl.h（接口声明；product_impl.c 由工程师在工程内自行实现，生成器不再产出）
        Map<String, Object> implModel = new LinkedHashMap<>();
        implModel.put("services", services);
        implModel.put("productId", root.get("productId"));
        render("impl/product_impl.h.ftl", implFolder, "product_impl", ".h", implModel);
        render("impl/action_results.h.ftl", implFolder, "action_results", ".h", implModel);
        render("impl/action_results.c.ftl", implFolder, "action_results", ".c", implModel);

        // 0.5 impl/event_occurred.h/.c：事件通知封装（仅当产品含事件时生成）
        if (hasEvents(services)) {
            render("impl/event_occurred.h.ftl", implFolder, "event_occurred", ".h", implModel);
            render("impl/event_occurred.c.ftl", implFolder, "event_occurred", ".c", implModel);
        }

        // 1. IID.h → product/iid/IID.h
        render("iid/IID.h.ftl", productFolder + "/iid", "IID", ".h", root);

        // 2. product/definition/Product_<org>_<model>.h/.c
        render("definition/product.h.ftl", definitionFolder, (String) root.get("productId"), ".h", root);
        render("definition/product.c.ftl", definitionFolder, (String) root.get("productId"), ".c", root);

        // 3. 每个服务的 definition 与 handler
        for (ServiceView svc : services) {
            String svcFolder = definitionFolder + "/" + svc.id();
            Map<String, Object> sModel = new LinkedHashMap<>();
            sModel.put("svc", svc);
            sModel.put("productId", root.get("productId"));
            sModel.put("implFolder", implFolder);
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
                    pModel.put("implFolder", implFolder);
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

            // handler → product/handler/<svcId>/：单属性 doGet/doSet、单方法 doInvoke 拆独立文件，服务级只做分发
            String handlerSvc = handlerFolder + "/" + svc.id();
            String propsHandler = handlerSvc + "/properties";
            String actionsHandler = handlerSvc + "/actions";
            Map<String, Object> hModel = new LinkedHashMap<>();
            hModel.put("svc", svc);
            hModel.put("productId", root.get("productId"));
            hModel.put("implFolder", implFolder);

            for (PropertyView pv : svc.properties) {
                if (pv.property.readable()) {
                    Map<String, Object> pm = new LinkedHashMap<>();
                    pm.put("svc", svc);
                    pm.put("pv", pv);
                    render("handler/property_doGet.h.ftl", propsHandler, pv.id() + "_doGet", ".h", pm);
                    render("handler/property_doGet.c.ftl", propsHandler, pv.id() + "_doGet", ".c", pm);
                }
                if (pv.property.writable()) {
                    Map<String, Object> pm = new LinkedHashMap<>();
                    pm.put("svc", svc);
                    pm.put("pv", pv);
                    render("handler/property_doSet.h.ftl", propsHandler, pv.id() + "_doSet", ".h", pm);
                    render("handler/property_doSet.c.ftl", propsHandler, pv.id() + "_doSet", ".c", pm);
                }
            }

            render("handler/doGet.h.ftl", handlerSvc, svc.id() + "_doGet", ".h", hModel);
            render("handler/doGet.c.ftl", handlerSvc, svc.id() + "_doGet", ".c", hModel);
            render("handler/doSet.h.ftl", handlerSvc, svc.id() + "_doSet", ".h", hModel);
            render("handler/doSet.c.ftl", handlerSvc, svc.id() + "_doSet", ".c", hModel);

            if (!svc.actions.isEmpty()) {
                for (ActionView av : svc.actions) {
                    Map<String, Object> am = new LinkedHashMap<>();
                    am.put("svc", svc);
                    am.put("av", av);
                    render("handler/action_doInvoke.h.ftl", actionsHandler, av.id() + "_doInvoke", ".h", am);
                    render("handler/action_doInvoke.c.ftl", actionsHandler, av.id() + "_doInvoke", ".c", am);
                }
                render("handler/doInvoke.h.ftl", handlerSvc, svc.id() + "_doInvoke", ".h", hModel);
                render("handler/doInvoke.c.ftl", handlerSvc, svc.id() + "_doInvoke", ".c", hModel);
            }
        }

        // 4. product/handler/OnPropertyGet / OnPropertySet / OnActionInvoke
        render("handler/OnPropertyGet.h.ftl", handlerFolder, "OnPropertyGet", ".h", root);
        render("handler/OnPropertyGet.c.ftl", handlerFolder, "OnPropertyGet", ".c", root);
        render("handler/OnPropertySet.h.ftl", handlerFolder, "OnPropertySet", ".h", root);
        render("handler/OnPropertySet.c.ftl", handlerFolder, "OnPropertySet", ".c", root);
        render("handler/OnActionInvoke.h.ftl", handlerFolder, "OnActionInvoke", ".h", root);
        render("handler/OnActionInvoke.c.ftl", handlerFolder, "OnActionInvoke", ".c", root);

        // 5. product/ProductCreate.c/.h：serialNumber 透传（决策 9）
        Map<String, Object> pcModel = new LinkedHashMap<>();
        pcModel.put("productId", root.get("productId"));
        pcModel.put("comment", root.get("comment"));
        render("ProductCreate.h.ftl", productFolder, "ProductCreate", ".h", pcModel);
        render("ProductCreate.c.ftl", productFolder, "ProductCreate", ".c", pcModel);

        return clazz;
    }

    /** 产品是否含事件（决定是否生成 impl/event_occurred.*）。 */
    private static boolean hasEvents(List<DeviceControlledCGenerator.ServiceView> services) {
        for (DeviceControlledCGenerator.ServiceView svc : services) {
            if (!svc.events.isEmpty()) {
                return true;
            }
        }
        return false;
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

            // 标记"是某组合属性的成员"（组合叶成员，即使自身 access 为空也要有 impl 读写）
            for (DeviceControlledCGenerator.PropertyView pv : svc.properties) {
                if (pv.combination()) {
                    for (Integer miid : pv.property.members()) {
                        DeviceControlledCGenerator.PropertyView mp = svc.propertyByIid.get(miid);
                        if (mp != null) {
                            mp.combinationMember = true;
                        }
                    }
                }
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