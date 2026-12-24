package cn.geekcity.xiot.support.code.generator.cpp.device.controlled;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ConstraintValue;
import cn.geekcity.xiot.spec.definition.property.ValueDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.common.handler.FileHandler;
import cn.geekcity.xiot.support.code.generator.common.utils.SpecTypeUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * C++ 设备端（受控端）代码生成器。
 *
 * <p>输出与 Java 受控端生成器相同的目录/类命名层级：
 * {@code <org>/<_type>/<_model>/<Device>.h/.cpp}、
 * {@code _service/<Service>.h/.cpp}、{@code properties|actions|events/<Class>.h/.cpp}。
 * 每个设备目录额外生成一份 CppSupport.h，提供 JSON 值转换辅助函数。
 */
public abstract class DeviceControlledCppGenerator implements FileHandler {

    private static final Set<String> CPP_KEYWORDS = new HashSet<>(Arrays.asList(
            "alignas", "alignof", "and", "and_eq", "asm", "auto", "bitand", "bitor",
            "bool", "break", "case", "catch", "char", "char8_t", "char16_t", "char32_t",
            "class", "compl", "concept", "const", "consteval", "constexpr", "constinit",
            "const_cast", "continue", "co_await", "co_return", "co_yield", "decltype",
            "default", "delete", "do", "double", "dynamic_cast", "else", "enum",
            "explicit", "export", "extern", "false", "float", "for", "friend", "goto",
            "if", "inline", "int", "long", "mutable", "namespace", "new", "noexcept",
            "not", "not_eq", "nullptr", "operator", "or", "or_eq", "private",
            "protected", "public", "register", "reinterpret_cast", "requires", "return",
            "short", "signed", "sizeof", "static", "static_assert", "static_cast",
            "struct", "switch", "template", "this", "thread_local", "throw", "true",
            "try", "typedef", "typeid", "typename", "union", "unsigned", "using",
            "virtual", "void", "volatile", "wchar_t", "while", "xor", "xor_eq"));

    public DeviceClazz createFiles(DeviceInstance instance) throws Exception {
        DeviceClazz clazz = new DeviceClazz(instance.type());

        mkdir("如果需要，创建组织目录", clazz.organization());
        mkdir("如果需要，创建设备类型目录", clazz.organization(), clazz.type());
        mkdir("如果需要，创建设备型号目录", clazz.organization(), clazz.type(), clazz.model());

        Model model = buildModel(instance, clazz);

        write(clazz.folder(), "CppSupport", ".h", CppSupportHeader.CONTENT);
        write(clazz.folder(), model.deviceClass, ".h", emitDeviceHeader(model));
        write(clazz.folder(), model.deviceClass, ".cpp", emitDeviceCpp(model));

        for (ServiceModel service : model.services) {
            mkdir("创建服务目录", service.folder);
            mkdir("创建服务属性目录", service.propertiesFolder);
            mkdir("创建服务动作目录", service.actionsFolder);
            mkdir("创建服务事件目录", service.eventsFolder);

            write(service.folder, service.className, ".h", emitServiceHeader(service));
            write(service.folder, service.className, ".cpp", emitServiceCpp(service));

            for (PropertyModel property : service.properties) {
                write(service.propertiesFolder, property.className, ".h", emitPropertyHeader(property));
                write(service.propertiesFolder, property.className, ".cpp", emitPropertyCpp(property));
            }
            for (ActionModel action : service.actions) {
                write(service.actionsFolder, action.className, ".h", emitActionHeader(action));
                write(service.actionsFolder, action.className, ".cpp", emitActionCpp(action));
            }
            for (EventModel event : service.events) {
                write(service.eventsFolder, event.className, ".h", emitEventHeader(event));
                write(service.eventsFolder, event.className, ".cpp", emitEventCpp(event));
            }
        }

        return clazz;
    }

    // ====================================================================
    // 模型
    // ====================================================================

    private static final class Model {
        DeviceInstance instance;
        String deviceClass;
        String deviceNamespace;
        String deviceFolder;
        String instanceType;
        String deviceComment;
        Map<String, String> descriptions = new LinkedHashMap<>();
        boolean hasServices;
        List<ServiceModel> services = new ArrayList<>();
    }

    private static final class ServiceModel {
        Service service;
        String folderName;
        String folder;
        String propertiesFolder;
        String actionsFolder;
        String eventsFolder;
        String namespace;
        String className;
        String instanceName;
        String fullName;
        String serviceType;
        String comment;
        Map<String, String> descriptions = new LinkedHashMap<>();
        List<PropertyModel> properties = new ArrayList<>();
        List<ActionModel> actions = new ArrayList<>();
        List<EventModel> events = new ArrayList<>();
        Map<Integer, PropertyModel> propertyByIid = new HashMap<>();
    }

    private static final class PropertyModel {
        Property<?> property;
        ServiceModel service;
        String folder;
        String namespace;
        String className;
        String instanceName;
        String fullName;
        String propertyType;
        DataFormat format;
        int iid;
        boolean writable;
        boolean readable;
        boolean notifiable;
        boolean argument;
        boolean scene;
        boolean timedWrite;
        boolean repeatedConflict;
        String comment;
        Map<String, String> descriptions = new LinkedHashMap<>();
        List<PropertyModel> memberProperties = new ArrayList<>();
    }

    private static final class ArgumentModel {
        PropertyModel prop;
        int min;
        int max;

        boolean optional() {
            return min == 0;
        }

        boolean list() {
            return max > 1;
        }

        boolean formatString() {
            DataFormat format = prop.format;
            return format == DataFormat.STRING || format == DataFormat.HEX || format == DataFormat.TLV8;
        }

        String fieldName() {
            return prop.instanceName + (list() ? "s" : "");
        }

        String methodName() {
            return "parse_" + prop.instanceName + (list() ? "s" : "");
        }
    }

    private static final class ActionModel {
        Action action;
        ServiceModel service;
        String className;
        String instanceName;
        String fullName;
        String actionType;
        String comment;
        Map<String, String> descriptions = new LinkedHashMap<>();
        List<ArgumentModel> argumentsIn = new ArrayList<>();
        List<ArgumentModel> argumentsOut = new ArrayList<>();
    }

    private static final class EventModel {
        Event event;
        ServiceModel service;
        String className;
        String instanceName;
        String fullName;
        String eventType;
        String comment;
        Map<String, String> descriptions = new LinkedHashMap<>();
        List<ArgumentModel> arguments = new ArrayList<>();
    }

    private Model buildModel(DeviceInstance instance, DeviceClazz clazz) {
        Model model = new Model();
        model.instance = instance;
        model.instanceType = instance.type().toString();
        model.deviceComment = commentOf(instance.description());
        model.descriptions = copyDescriptions(instance.description());
        model.deviceFolder = clazz.folder();
        model.deviceNamespace = namespaceOf(clazz.folder());
        model.deviceClass = cleanClass(SpecTypeUtils.getClassName(instance.type()));

        Set<Integer> repeatedServices = duplicateIids(instance.services());
        for (Service service : instance.services().values()) {
            ServiceModel sm = new ServiceModel();
            sm.service = service;
            boolean repeated = repeatedServices.contains(service.iid());
            String typeName = repeated ? service.type().name() + service.iid() : service.type().name();

            int version = service.type().version();
            for (Property<?> property : service.properties().values()) {
                if (property.type().version() > version) {
                    version = property.type().version();
                }
            }
            for (Action action : service.actions().values()) {
                if (action.type().version() > version) {
                    version = action.type().version();
                }
            }
            for (Event event : service.events().values()) {
                if (event.type().version() > version) {
                    version = event.type().version();
                }
            }

            sm.className = cleanClass(SpecTypeUtils.getClassName(
                    service.type().type(), typeName, version));
            sm.instanceName = cleanIdent(SpecTypeUtils.getInstanceName(service.type().type(), typeName));
            sm.folderName = "_" + safeFolder(typeName.replace("-", ""));
            sm.folder = model.deviceFolder + "/" + sm.folderName;
            sm.propertiesFolder = sm.folder + "/properties";
            sm.actionsFolder = sm.folder + "/actions";
            sm.eventsFolder = sm.folder + "/events";
            sm.namespace = namespaceOf(sm.folder);
            sm.fullName = "::" + sm.namespace + "::" + sm.className;
            sm.serviceType = service.type().toString();
            sm.comment = commentOf(service.description());
            sm.descriptions = copyDescriptions(service.description());

            Set<Integer> repeatedProperties = duplicateIids(service.properties());
            for (Property<?> property : service.properties().values()) {
                PropertyModel pm = new PropertyModel();
                pm.property = property;
                pm.service = sm;
                pm.folder = sm.propertiesFolder;
                pm.namespace = namespaceOf(sm.propertiesFolder);
                pm.repeatedConflict = repeatedProperties.contains(property.iid());
                String propertyTypeName = pm.repeatedConflict
                        ? property.type().name() + property.iid() : property.type().name();
                pm.className = cleanClass(SpecTypeUtils.getClassName(
                        property.type().type(), propertyTypeName, property.type().version()));
                pm.instanceName = cleanIdent(SpecTypeUtils.getInstanceName(
                        property.type().type(), propertyTypeName));
                pm.fullName = "::" + pm.namespace + "::" + pm.className;
                pm.propertyType = property.type().toString();
                pm.format = property.format();
                pm.iid = property.iid();
                pm.writable = property.writable();
                pm.readable = property.readable();
                pm.notifiable = property.notifiable();
                pm.argument = property.argument();
                pm.scene = property.scene();
                pm.timedWrite = property.timedWrite();
                pm.comment = commentOf(property.description());
                pm.descriptions = copyDescriptions(property.description());
                sm.properties.add(pm);
                sm.propertyByIid.put(pm.iid, pm);
            }

            for (PropertyModel pm : sm.properties) {
                for (Integer memberIid : pm.property.members()) {
                    PropertyModel member = sm.propertyByIid.get(memberIid);
                    if (member != null) {
                        pm.memberProperties.add(member);
                    } else {
                        System.out.println("error, member property not found: " + memberIid);
                    }
                }
            }

            Set<Integer> repeatedActions = duplicateIids(service.actions());
            for (Action action : service.actions().values()) {
                ActionModel am = new ActionModel();
                am.action = action;
                am.service = sm;
                boolean rep = repeatedActions.contains(action.iid());
                String actionTypeName = rep ? action.type().name() + action.iid() : action.type().name();
                am.className = cleanClass(SpecTypeUtils.getClassName(
                        action.type().type(), actionTypeName, action.type().version()));
                am.instanceName = cleanIdent(SpecTypeUtils.getInstanceName(
                        action.type().type(), actionTypeName));
                am.fullName = "::" + namespaceOf(sm.actionsFolder) + "::" + am.className;
                am.actionType = action.type().toString();
                am.comment = commentOf(action.description());
                am.descriptions = copyDescriptions(action.description());
                buildArguments(am.argumentsIn, action.in(), sm);
                buildArguments(am.argumentsOut, action.out(), sm);
                sm.actions.add(am);
            }

            Set<Integer> repeatedEvents = duplicateIids(service.events());
            for (Event event : service.events().values()) {
                EventModel em = new EventModel();
                em.event = event;
                em.service = sm;
                boolean rep = repeatedEvents.contains(event.iid());
                String eventTypeName = rep ? event.type().name() + event.iid() : event.type().name();
                em.className = cleanClass(SpecTypeUtils.getClassName(
                        event.type().type(), eventTypeName, event.type().version()));
                em.instanceName = cleanIdent(SpecTypeUtils.getInstanceName(
                        event.type().type(), eventTypeName));
                em.fullName = "::" + namespaceOf(sm.eventsFolder) + "::" + em.className;
                em.eventType = event.type().toString();
                em.comment = commentOf(event.description());
                em.descriptions = copyDescriptions(event.description());
                buildArguments(em.arguments, event.arguments(), sm);
                sm.events.add(em);
            }

            model.services.add(sm);
        }
        model.hasServices = !model.services.isEmpty();
        return model;
    }

    private void buildArguments(List<ArgumentModel> target, Map<Integer, Argument> arguments, ServiceModel sm) {
        for (Map.Entry<Integer, Argument> entry : new TreeMap<>(arguments).entrySet()) {
            Argument argument = entry.getValue();
            PropertyModel prop = sm.propertyByIid.get(argument.piid());
            if (prop == null) {
                System.out.println("error, argument not found: " + argument.piid());
                continue;
            }
            ArgumentModel am = new ArgumentModel();
            am.prop = prop;
            am.min = argument.minRepeat();
            am.max = argument.maxRepeat();
            target.add(am);
        }
    }

    private static Set<Integer> duplicateIids(Map<Integer, ?> map) {
        Set<Integer> repeated = new LinkedHashSet<>();
        Map<String, Integer> seen = new HashMap<>();
        for (Map.Entry<Integer, ?> entry : map.entrySet()) {
            Object value = entry.getValue();
            String name = null;
            if (value instanceof Service) {
                name = ((Service) value).type().name();
            } else if (value instanceof Property) {
                name = ((Property<?>) value).type().name();
            } else if (value instanceof Action) {
                name = ((Action) value).type().name();
            } else if (value instanceof Event) {
                name = ((Event) value).type().name();
            }
            if (name == null) {
                continue;
            }
            if (seen.containsKey(name)) {
                repeated.add(entry.getKey());
                repeated.add(seen.get(name));
            } else {
                seen.put(name, entry.getKey());
            }
        }
        return repeated;
    }

    private static Map<String, String> copyDescriptions(Map<String, String> description) {
        Map<String, String> result = new LinkedHashMap<>();
        if (description != null) {
            for (Map.Entry<String, String> entry : description.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    result.put(entry.getKey(), entry.getValue());
                }
            }
        }
        return result;
    }

    private static String commentOf(Map<String, String> description) {
        if (description == null) {
            return "";
        }
        String comment = description.get("zh-CN");
        if (comment == null || comment.trim().isEmpty()) {
            comment = description.get("en-US");
        }
        return comment == null ? "" : comment;
    }

    // ====================================================================
    // 命名与类型
    // ====================================================================

    private static String cleanIdent(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "x";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '_') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        String value = sb.toString();
        if (value.isEmpty()) {
            return "x";
        }
        if (Character.isDigit(value.charAt(0))) {
            value = "x_" + value;
        }
        if (CPP_KEYWORDS.contains(value)) {
            value = value + "_";
        }
        return value;
    }

    private static String cleanClass(String raw) {
        String value = cleanIdent(raw);
        if (CPP_KEYWORDS.contains(value)) {
            value = value + "_";
        }
        return value;
    }

    private static String safeFolder(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "x";
        }
        return raw.replace("/", "_").replace("\\", "_").replace("..", "__");
    }

    private static String namespaceOf(String folder) {
        List<String> parts = new ArrayList<>();
        String normalized = folder.replace("-", "");
        for (String segment : normalized.split("/")) {
            String s = segment;
            while (s.startsWith("_")) {
                s = s.substring(1);
            }
            s = cleanIdent(s);
            if (!s.isEmpty()) {
                parts.add(s);
            }
        }
        if (parts.isEmpty()) {
            return "xiot::generated";
        }
        return "xiot::generated::" + String.join("::", parts);
    }

    private static String includeGuard(String folder, String className) {
        String raw = folder + "/" + className;
        StringBuilder sb = new StringBuilder("XIOT_GENERATED_CPP_");
        for (int i = 0; i < raw.length(); i++) {
            char c = Character.toUpperCase(raw.charAt(i));
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        sb.append("_H_");
        return sb.toString();
    }

    private static String baseType(PropertyModel prop) {
        switch (prop.format) {
            case BOOL:
                return "bool";
            case UINT8:
            case UINT16:
            case INT8:
            case INT16:
            case INT32:
            case BITMAP8:
            case BITMAP16:
                return "int";
            case UINT32:
            case INT64:
            case TIMESTAMP:
            case BITMAP32:
                return "int64_t";
            case FLOAT:
                return "double";
            case STRING:
            case HEX:
            case TLV8:
                return "std::string";
            case ARRAY:
                return "xiot::json::JsonArray";
            case COMBINATION:
                return prop.fullName + "::Value";
            case UNKNOWN:
            default:
                return "xiot::json::JsonValue";
        }
    }

    private static String propertyValueType(PropertyModel prop) {
        if (prop.format == DataFormat.COMBINATION) {
            return "Value";
        }
        return baseType(prop);
    }

    private static String argDeclType(ArgumentModel arg) {
        String base = baseType(arg.prop);
        String type = arg.list() ? "std::vector<" + base + ">" : base;
        if (arg.optional()) {
            type = "std::optional<" + type + ">";
        }
        return type;
    }

    private static String parseExpr(PropertyModel prop, String jsonExpr) {
        if (prop.format == DataFormat.COMBINATION) {
            return prop.fullName + "::Value(" + jsonExpr + ")";
        }
        switch (prop.format) {
            case BOOL:
                return "::xiot::generated::boolValue(" + jsonExpr + ")";
            case UINT8:
            case UINT16:
            case INT8:
            case INT16:
            case INT32:
            case BITMAP8:
            case BITMAP16:
                return "::xiot::generated::intValue(" + jsonExpr + ")";
            case UINT32:
            case INT64:
            case TIMESTAMP:
            case BITMAP32:
                return "::xiot::generated::longValue(" + jsonExpr + ")";
            case FLOAT:
                return "::xiot::generated::doubleValue(" + jsonExpr + ")";
            case STRING:
            case HEX:
            case TLV8:
                return "::xiot::generated::stringValue(" + jsonExpr + ")";
            case ARRAY:
                return "::xiot::generated::arrayValue(" + jsonExpr + ")";
            case UNKNOWN:
            default:
                return jsonExpr;
        }
    }

    private static String toJsonExpr(PropertyModel prop, String valueExpr) {
        if (prop.format == DataFormat.COMBINATION) {
            return valueExpr + ".toMap()";
        }
        return "::xiot::generated::toJsonValue(" + valueExpr + ")";
    }

    private static String cppString(String value) {
        if (value == null) {
            return "\"\"";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '"':
                    sb.append("\\\"");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                default:
                    if (c < 0x20 || c == 0x7f) {
                        sb.append(String.format("\\%03o", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private static String jsonLiteral(Object raw) {
        if (raw == null) {
            return "xiot::json::JsonValue()";
        }
        if (raw instanceof Boolean) {
            return "xiot::json::JsonValue(" + raw + ")";
        }
        if (raw instanceof String) {
            return "xiot::json::JsonValue(std::string(" + cppString((String) raw) + "))";
        }
        if (raw instanceof Float || raw instanceof Double) {
            double d = ((Number) raw).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                return "xiot::json::JsonValue(std::string(" + cppString(String.valueOf(raw)) + "))";
            }
            String text = raw instanceof Float ? Float.toString((Float) raw) : Double.toString(d);
            return "xiot::json::JsonValue(static_cast<double>(" + text + "))";
        }
        if (raw instanceof Number) {
            long l = ((Number) raw).longValue();
            if (l == Long.MIN_VALUE) {
                return "xiot::json::JsonValue(static_cast<int64_t>(-9223372036854775807LL - 1))";
            }
            return "xiot::json::JsonValue(static_cast<int64_t>(" + l + "LL))";
        }
        return "xiot::json::JsonValue(std::string(" + cppString(String.valueOf(raw)) + "))";
    }

    private static String docComment(String comment, String indent) {
        if (comment == null || comment.trim().isEmpty()) {
            return "";
        }
        String safe = comment.replace("*/", "* /");
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("/**\n");
        for (String line : safe.split("\\r?\\n", -1)) {
            sb.append(indent).append(" * ").append(line).append("\n");
        }
        sb.append(indent).append(" */\n");
        return sb.toString();
    }

    private static String descriptionPuts(Map<String, String> descriptions, String indent) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : descriptions.entrySet()) {
            sb.append(indent).append("description().put(")
                    .append(cppString(entry.getKey())).append(", ")
                    .append(cppString(entry.getValue())).append(");\n");
        }
        return sb.toString();
    }

    private static String headerPrologue(String guard, String includes) {
        return "// Generated by xiot-codegen. Do not edit.\n"
                + "#ifndef " + guard + "\n"
                + "#define " + guard + "\n\n"
                + includes;
    }

    private static String headerEpilogue(String guard) {
        return "\n#endif  // " + guard + "\n";
    }

    // ====================================================================
    // Device
    // ====================================================================

    private String emitDeviceHeader(Model model) {
        String guard = includeGuard(model.deviceFolder, model.deviceClass);
        StringBuilder sb = new StringBuilder();
        sb.append(headerPrologue(guard,
                "#include <functional>\n"
                        + "#include <memory>\n"
                        + "#include <string>\n\n"
                        + "#include \"xiot/spec/Urn.h\"\n"
                        + "#include \"xiot/support/Controlled.h\"\n\n"
                        + "#include \"CppSupport.h\"\n"));
        for (ServiceModel service : model.services) {
            sb.append("#include \"").append(service.folderName).append("/")
                    .append(service.className).append(".h\"\n");
        }
        sb.append("\nnamespace ").append(model.deviceNamespace).append(" {\n\n");
        sb.append(docComment(model.deviceComment, ""));
        sb.append("class ").append(model.deviceClass).append(" : public ::xiot::support::DeviceControlled {\n");
        sb.append("public:\n");
        sb.append("    static constexpr const char* TYPE = ").append(cppString(model.instanceType)).append(";\n\n");
        sb.append("    explicit ").append(model.deviceClass).append("(const std::string& did);\n");
        sb.append("    ").append(model.deviceClass).append("(const std::string& did, const ::xiot::spec::Summary& summary);\n");
        sb.append("    ").append(model.deviceClass).append("();\n\n");
        for (ServiceModel service : model.services) {
            sb.append(docComment(service.comment, "    "));
            sb.append("    std::shared_ptr<").append(service.fullName).append("> _")
                    .append(service.instanceName).append("() const;\n\n");
        }
        sb.append("};\n\n");
        sb.append("}  // namespace ").append(model.deviceNamespace).append("\n");
        sb.append(headerEpilogue(guard));
        return sb.toString();
    }

    private String emitDeviceCpp(Model model) {
        StringBuilder sb = new StringBuilder();
        sb.append("#include \"").append(model.deviceClass).append(".h\"\n\n");
        sb.append("namespace ").append(model.deviceNamespace).append(" {\n\n");
        sb.append(model.deviceClass).append("::").append(model.deviceClass)
                .append("(const std::string& did)\n");
        sb.append("    : ").append(model.deviceClass).append("(did, ::xiot::spec::Summary(TYPE)) {\n");
        sb.append("}\n\n");
        sb.append(model.deviceClass).append("::").append(model.deviceClass)
                .append("(const std::string& did, const ::xiot::spec::Summary& summary)\n");
        sb.append("    : ").append(model.deviceClass).append("() {\n");
        sb.append("    this->did(did);\n");
        sb.append("    this->summary(summary);\n");
        sb.append("}\n\n");
        sb.append(model.deviceClass).append("::").append(model.deviceClass)
                .append("()\n    : ::xiot::support::DeviceControlled(::xiot::spec::DeviceType(TYPE)) {\n");
        sb.append(descriptionPuts(model.descriptions, "    "));
        for (ServiceModel service : model.services) {
            sb.append("    addService(std::make_shared<").append(service.fullName)
                    .append(">([this]() { return this->did(); }));\n");
        }
        sb.append("}\n\n");
        for (ServiceModel service : model.services) {
            sb.append("std::shared_ptr<").append(service.fullName).append("> ")
                    .append(model.deviceClass).append("::_").append(service.instanceName)
                    .append("() const {\n");
            sb.append("    const auto it = services().find(").append(service.fullName).append("::IID);\n");
            sb.append("    if (it == services().end()) return nullptr;\n");
            sb.append("    return std::dynamic_pointer_cast<").append(service.fullName).append(">(it->second);\n");
            sb.append("}\n\n");
        }
        sb.append("}  // namespace ").append(model.deviceNamespace).append("\n");
        return sb.toString();
    }

    // ====================================================================
    // Service
    // ====================================================================

    private String emitServiceHeader(ServiceModel service) {
        String guard = includeGuard(service.folder, service.className);
        StringBuilder sb = new StringBuilder();
        sb.append(headerPrologue(guard,
                "#include <functional>\n"
                        + "#include <memory>\n"
                        + "#include <string>\n\n"
                        + "#include \"xiot/spec/Urn.h\"\n"
                        + "#include \"xiot/support/Controlled.h\"\n\n"
                        + "#include \"../CppSupport.h\"\n"));
        for (PropertyModel property : service.properties) {
            sb.append("#include \"properties/").append(property.className).append(".h\"\n");
        }
        for (ActionModel action : service.actions) {
            sb.append("#include \"actions/").append(action.className).append(".h\"\n");
        }
        for (EventModel event : service.events) {
            sb.append("#include \"events/").append(event.className).append(".h\"\n");
        }
        sb.append("\nnamespace ").append(service.namespace).append(" {\n\n");
        sb.append(docComment(service.comment, ""));
        sb.append("class ").append(service.className).append(" : public ::xiot::support::ServiceControlled {\n");
        sb.append("public:\n");
        sb.append("    static constexpr int IID = ").append(service.service.iid()).append(";\n");
        sb.append("    static constexpr const char* TYPE = ").append(cppString(service.serviceType)).append(";\n\n");
        sb.append("    explicit ").append(service.className)
                .append("(std::function<std::string()> did);\n\n");
        for (PropertyModel property : service.properties) {
            sb.append(docComment(property.comment, "    "));
            sb.append("    std::shared_ptr<").append(property.fullName).append("> _")
                    .append(property.instanceName).append("() const;\n\n");
        }
        for (ActionModel action : service.actions) {
            sb.append(docComment(action.comment, "    "));
            sb.append("    std::shared_ptr<").append(action.fullName).append("> _")
                    .append(action.instanceName).append("() const;\n\n");
        }
        for (EventModel event : service.events) {
            sb.append(docComment(event.comment, "    "));
            sb.append("    std::shared_ptr<").append(event.fullName).append("> _")
                    .append(event.instanceName).append("() const;\n\n");
        }
        sb.append("};\n\n");
        sb.append("}  // namespace ").append(service.namespace).append("\n");
        sb.append(headerEpilogue(guard));
        return sb.toString();
    }

    private String emitServiceCpp(ServiceModel service) {
        StringBuilder sb = new StringBuilder();
        sb.append("#include \"").append(service.className).append(".h\"\n\n");
        sb.append("namespace ").append(service.namespace).append(" {\n\n");
        sb.append(service.className).append("::").append(service.className)
                .append("(std::function<std::string()> did)\n");
        sb.append("    : ::xiot::support::ServiceControlled(IID, ::xiot::spec::ServiceType(TYPE)) {\n");
        sb.append("    (void)did;\n");
        sb.append(descriptionPuts(service.descriptions, "    "));
        for (PropertyModel property : service.properties) {
            sb.append("    properties()[")
                    .append(property.fullName).append("::IID] = std::make_shared<")
                    .append(property.fullName).append(">(did, [this]() { return this->iid(); });\n");
        }
        for (ActionModel action : service.actions) {
            sb.append("    actions()[")
                    .append(action.fullName).append("::IID] = std::make_shared<")
                    .append(action.fullName).append(">();\n");
        }
        for (EventModel event : service.events) {
            sb.append("    events()[")
                    .append(event.fullName).append("::IID] = std::make_shared<")
                    .append(event.fullName).append(">(IID);\n");
        }
        sb.append("}\n\n");
        for (PropertyModel property : service.properties) {
            emitAccessor(sb, service, property.fullName, property.instanceName, "properties");
        }
        for (ActionModel action : service.actions) {
            emitAccessor(sb, service, action.fullName, action.instanceName, "actions");
        }
        for (EventModel event : service.events) {
            emitAccessor(sb, service, event.fullName, event.instanceName, "events");
        }
        sb.append("}  // namespace ").append(service.namespace).append("\n");
        return sb.toString();
    }

    private void emitAccessor(StringBuilder sb, ServiceModel service, String childFullName,
                              String instanceName, String mapName) {
        sb.append("std::shared_ptr<").append(childFullName).append("> ")
                .append(service.className).append("::_").append(instanceName).append("() const {\n");
        sb.append("    const auto it = ").append(mapName).append("().find(")
                .append(childFullName).append("::IID);\n");
        sb.append("    if (it == ").append(mapName).append("().end()) return nullptr;\n");
        sb.append("    return std::dynamic_pointer_cast<").append(childFullName).append(">(it->second);\n");
        sb.append("}\n\n");
    }

    // ====================================================================
    // Property
    // ====================================================================

    private String emitPropertyHeader(PropertyModel property) {
        String guard = includeGuard(property.folder, property.className);
        StringBuilder sb = new StringBuilder();
        sb.append(headerPrologue(guard,
                "#include <cstdint>\n"
                        + "#include <functional>\n"
                        + "#include <map>\n"
                        + "#include <memory>\n"
                        + "#include <string>\n"
                        + "#include <vector>\n\n"
                        + "#include \"xiot/json/Json.h\"\n"
                        + "#include \"xiot/spec/DataValue.h\"\n"
                        + "#include \"xiot/spec/Instance.h\"\n"
                        + "#include \"xiot/spec/Status.h\"\n"
                        + "#include \"xiot/spec/Urn.h\"\n"
                        + "#include \"xiot/support/Controlled.h\"\n\n"
                        + "#include \"../../CppSupport.h\"\n"));
        if (property.format == DataFormat.COMBINATION) {
            for (PropertyModel member : property.memberProperties) {
                sb.append("#include \"").append(member.className).append(".h\"\n");
            }
        }
        sb.append("\nnamespace ").append(property.namespace).append(" {\n\n");
        sb.append(docComment(property.comment, ""));
        sb.append("class ").append(property.className)
                .append(" : public ::xiot::support::PropertyControlled {\n");
        sb.append("public:\n");
        sb.append("    static constexpr int IID = ").append(property.iid).append(";\n");
        sb.append("    static constexpr const char* TYPE = ").append(cppString(property.propertyType)).append(";\n\n");
        if (property.format == DataFormat.COMBINATION) {
            emitCombinationHeader(sb, property);
        }
        sb.append("    using ValueType = ").append(propertyValueType(property)).append(";\n\n");
        sb.append("    explicit ").append(property.className)
                .append("(std::function<std::string()> did, std::function<int()> siid);\n");
        sb.append("    ").append(property.className).append("();\n\n");
        if (property.readable) {
            sb.append("    ").append(property.className)
                    .append("& doGet(std::function<ValueType()> getter);\n");
        }
        if (property.writable) {
            sb.append("    ").append(property.className)
                    .append("& doSet(std::function<void(const ValueType&)> setter);\n");
        }
        sb.append("    ValueType getTyped() const;\n");
        sb.append("    void setTyped(const ValueType& value) const;\n");
        sb.append("    void changeTyped(const ValueType& value);\n");
        if (property.format == DataFormat.COMBINATION) {
            sb.append("\nprotected:\n");
            sb.append("    xiot::json::JsonValue valueOf(const std::map<int, xiot::json::JsonValue>& value) const override;\n");
            sb.append("    std::map<int, xiot::json::JsonValue> toMap(const xiot::json::JsonValue& value) const override;\n");
        }
        sb.append("};\n\n");
        sb.append("}  // namespace ").append(property.namespace).append("\n");
        sb.append(headerEpilogue(guard));
        return sb.toString();
    }

    private void emitCombinationHeader(StringBuilder sb, PropertyModel property) {
        sb.append("    class Value {\n");
        sb.append("    public:\n");
        for (PropertyModel member : property.memberProperties) {
            sb.append("        ").append(member.fullName).append(" ")
                    .append(member.instanceName).append(";\n");
        }
        if (!property.memberProperties.isEmpty()) {
            sb.append("\n");
        }
        sb.append("        Value() = default;\n");
        sb.append("        explicit Value(const std::map<int, xiot::json::JsonValue>& value);\n");
        sb.append("        explicit Value(const xiot::json::JsonValue& value);\n");
        sb.append("        xiot::json::JsonValue toMap() const;\n");
        sb.append("    };\n\n");
    }

    private String emitPropertyCpp(PropertyModel property) {
        StringBuilder sb = new StringBuilder();
        sb.append("#include \"").append(property.className).append(".h\"\n\n");
        sb.append("namespace ").append(property.namespace).append(" {\n\n");

        if (property.format == DataFormat.COMBINATION) {
            emitCombinationCpp(sb, property);
        }

        sb.append(property.className).append("::").append(property.className)
                .append("(std::function<std::string()> did, std::function<int()> siid)\n");
        sb.append("    : ").append(property.className).append("() {\n");
        sb.append("    this->didSupplier(std::move(did));\n");
        sb.append("    this->siidSupplier(std::move(siid));\n");
        sb.append("}\n\n");

        sb.append(property.className).append("::").append(property.className).append("()\n");
        sb.append("    : ::xiot::support::PropertyControlled(IID, ::xiot::spec::PropertyType(TYPE),\n");
        sb.append("          ::xiot::spec::Access(")
                .append(property.writable && !property.timedWrite).append(", ")
                .append(property.readable).append(", ")
                .append(property.notifiable).append(", ")
                .append(property.argument).append(", ")
                .append(property.scene).append(", ")
                .append(property.timedWrite).append("), ")
                .append("::xiot::spec::DataFormat::").append(property.format.name()).append(") {\n");
        sb.append(descriptionPuts(property.descriptions, "    "));
        if (property.property.unit() != null && !property.property.unit().isEmpty()) {
            sb.append("    unit(").append(cppString(property.property.unit())).append(");\n");
        }
        emitConstraint(sb, property);
        sb.append("}\n\n");

        if (property.readable) {
            sb.append(property.className).append("& ").append(property.className)
                    .append("::doGet(std::function<ValueType()> getter) {\n");
            sb.append("    ::xiot::support::PropertyControlled::getter([getter]() {\n");
            sb.append("        const ValueType value = getter();\n");
            sb.append("        return ").append(toJsonExpr(property, "value")).append(";\n");
            sb.append("    });\n");
            sb.append("    return *this;\n");
            sb.append("}\n\n");
        }
        if (property.writable) {
            sb.append(property.className).append("& ").append(property.className)
                    .append("::doSet(std::function<void(const ValueType&)> setter) {\n");
            sb.append("    ::xiot::support::PropertyControlled::setter([setter](const xiot::json::JsonValue& value) {\n");
            sb.append("        setter(").append(parseExpr(property, "value")).append(");\n");
            sb.append("    });\n");
            sb.append("    return *this;\n");
            sb.append("}\n\n");
        }

        sb.append(property.className).append("::ValueType ").append(property.className).append("::getTyped() const {\n");
        sb.append("    const xiot::json::JsonValue value = ::xiot::support::PropertyControlled::get();\n");
        sb.append("    return ").append(parseExpr(property, "value")).append(";\n");
        sb.append("}\n\n");

        sb.append("void ").append(property.className).append("::setTyped(const ValueType& value) const {\n");
        sb.append("    ::xiot::support::PropertyControlled::set(")
                .append(toJsonExpr(property, "value")).append(");\n");
        sb.append("}\n\n");

        sb.append("void ").append(property.className).append("::changeTyped(const ValueType& value) {\n");
        sb.append("    ::xiot::support::PropertyControlled::doChange(")
                .append(toJsonExpr(property, "value")).append(");\n");
        sb.append("}\n\n");

        if (property.format == DataFormat.COMBINATION) {
            sb.append("xiot::json::JsonValue ").append(property.className)
                    .append("::valueOf(const std::map<int, xiot::json::JsonValue>& value) const {\n");
            sb.append("    return Value(value).toMap();\n");
            sb.append("}\n\n");
            sb.append("std::map<int, xiot::json::JsonValue> ").append(property.className)
                    .append("::toMap(const xiot::json::JsonValue& value) const {\n");
            sb.append("    return ::xiot::generated::jsonToIntMap(value);\n");
            sb.append("}\n\n");
        }

        sb.append("}  // namespace ").append(property.namespace).append("\n");
        return sb.toString();
    }

    private void emitCombinationCpp(StringBuilder sb, PropertyModel property) {
        String cls = property.className + "::Value";
        sb.append(cls).append("::Value(const std::map<int, xiot::json::JsonValue>& value) {\n");
        sb.append("    try {\n");
        for (PropertyModel member : property.memberProperties) {
            sb.append("        {\n");
            sb.append("            const auto it = value.find(").append(member.fullName).append("::IID);\n");
            sb.append("            if (it != value.end()) {\n");
            sb.append("                ").append(member.instanceName).append(".putValue(it->second);\n");
            sb.append("            }\n");
            sb.append("        }\n");
        }
        sb.append("    } catch (const ::xiot::spec::IotError&) {\n");
        sb.append("    }\n");
        sb.append("}\n\n");

        sb.append(cls).append("::Value(const xiot::json::JsonValue& value)\n");
        sb.append("    : Value(::xiot::generated::jsonToIntMap(value)) {\n");
        sb.append("}\n\n");

        sb.append("xiot::json::JsonValue ").append(cls).append("::toMap() const {\n");
        sb.append("    xiot::json::JsonObject object;\n");
        for (PropertyModel member : property.memberProperties) {
            sb.append("    object.put(std::to_string(").append(member.fullName)
                    .append("::IID), ").append(member.instanceName).append(".getValue());\n");
        }
        sb.append("    return xiot::json::JsonValue(object);\n");
        sb.append("}\n\n");
    }

    private void emitConstraint(StringBuilder sb, PropertyModel property) {
        ConstraintValue<?> constraint = property.property.constraintValue();
        if (constraint == null) {
            return;
        }
        String format = "::xiot::spec::DataFormat::" + property.format.name();
        if (constraint instanceof ValueRange) {
            ValueRange<?> range = (ValueRange<?>) constraint;
            Object min = range.minValue() == null ? null : range.minValue().rawValue();
            Object max = range.maxValue() == null ? null : range.maxValue().rawValue();
            Object step = range.stepValue() == null ? null : range.stepValue().rawValue();
            sb.append("    constraintValue(std::make_shared<::xiot::spec::ValueRange>(")
                    .append(format).append(", ")
                    .append(jsonLiteral(min)).append(", ")
                    .append(jsonLiteral(max));
            if (step != null) {
                sb.append(", ").append(jsonLiteral(step));
            }
            sb.append("));\n");
        } else if (constraint instanceof ValueList) {
            ValueList<?> list = (ValueList<?>) constraint;
            sb.append("    {\n");
            sb.append("        std::vector<::xiot::spec::ValueDefinition> valueList;\n");
            int index = 0;
            for (ValueDefinition<?> item : list.values()) {
                Object raw = item.value() == null ? null : item.value().rawValue();
                sb.append("        {\n");
                sb.append("            ::xiot::spec::Description _map").append(index).append(";\n");
                if (item.description() != null) {
                    for (Map.Entry<String, String> entry : item.description().entrySet()) {
                        if (entry.getKey() != null && entry.getValue() != null) {
                            sb.append("            _map").append(index).append(".put(")
                                    .append(cppString(entry.getKey())).append(", ")
                                    .append(cppString(entry.getValue())).append(");\n");
                        }
                    }
                }
                sb.append("            valueList.emplace_back(")
                        .append(format).append(", ")
                        .append(jsonLiteral(raw)).append(", _map").append(index).append(");\n");
                sb.append("        }\n");
                index++;
            }
            sb.append("        constraintValue(std::make_shared<::xiot::spec::ValueList>(std::move(valueList)));\n");
            sb.append("    }\n");
        } else if (constraint instanceof ValueLength) {
            ValueLength length = (ValueLength) constraint;
            sb.append("    constraintValue(std::make_shared<::xiot::spec::Length>(")
                    .append(length.minLength() == null ? 0 : length.minLength()).append(", ")
                    .append(length.maxLength() == null ? 0 : length.maxLength()).append("));\n");
        }
    }

    // ====================================================================
    // Action
    // ====================================================================

    private String emitActionHeader(ActionModel action) {
        String guard = includeGuard(action.service.actionsFolder, action.className);
        StringBuilder sb = new StringBuilder();
        sb.append(headerPrologue(guard,
                "#include <cstdint>\n"
                        + "#include <map>\n"
                        + "#include <memory>\n"
                        + "#include <optional>\n"
                        + "#include <stdexcept>\n"
                        + "#include <string>\n"
                        + "#include <vector>\n\n"
                        + "#include \"xiot/json/Json.h\"\n"
                        + "#include \"xiot/spec/Instance.h\"\n"
                        + "#include \"xiot/spec/Operation.h\"\n"
                        + "#include \"xiot/spec/Status.h\"\n"
                        + "#include \"xiot/spec/Urn.h\"\n"
                        + "#include \"xiot/spec/Xid.h\"\n"
                        + "#include \"xiot/support/Controlled.h\"\n\n"
                        + "#include \"../../CppSupport.h\"\n"));

        Set<String> includedProps = new LinkedHashSet<>();
        for (ArgumentModel arg : action.argumentsIn) {
            if (includedProps.add(arg.prop.className)) {
                sb.append("#include \"../properties/").append(arg.prop.className).append(".h\"\n");
            }
        }
        for (ArgumentModel arg : action.argumentsOut) {
            if (includedProps.add(arg.prop.className)) {
                sb.append("#include \"../properties/").append(arg.prop.className).append(".h\"\n");
            }
        }

        boolean hasOut = !action.argumentsOut.isEmpty();
        String resultType = hasOut ? "Result" : "void";

        sb.append("\nnamespace ").append(namespaceOf(action.service.actionsFolder)).append(" {\n\n");
        sb.append(docComment(action.comment, ""));
        sb.append("class ").append(action.className)
                .append(" : public ::xiot::support::ActionControlled {\n");
        sb.append("public:\n");
        sb.append("    static constexpr int IID = ").append(action.action.iid()).append(";\n");
        sb.append("    static constexpr const char* TYPE = ").append(cppString(action.actionType)).append(";\n\n");

        if (hasOut) {
            emitActionResultHeader(sb, action);
        }
        emitInvocationHeader(sb, action, resultType);

        sb.append("    ").append(action.className).append("();\n");
        sb.append("    void doInvoke(std::shared_ptr<Invocation> invocation);\n");
        sb.append("    ::xiot::spec::ActionOperation invoke(::xiot::spec::ActionOperation action) override;\n");
        sb.append("    ").append(resultType).append(" invoke(")
                .append(invocationParams(action)).append(");\n\n");
        sb.append("private:\n");
        sb.append("    std::shared_ptr<Invocation> invocation_;\n");
        for (ArgumentModel arg : action.argumentsIn) {
            sb.append("    ").append(argDeclType(arg)).append(" ").append(arg.methodName())
                    .append("(const ::xiot::spec::ArgumentMap& argument);\n");
        }
        if (!action.argumentsIn.isEmpty()) {
            sb.append("    void check(const ::xiot::spec::ArgumentOperation* argument, int min, int max);\n");
        }
        sb.append("};\n\n");
        sb.append("}  // namespace ").append(namespaceOf(action.service.actionsFolder)).append("\n");
        sb.append(headerEpilogue(guard));
        return sb.toString();
    }

    private String invocationParams(ActionModel action) {
        StringBuilder sb = new StringBuilder();
        for (ArgumentModel arg : action.argumentsIn) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append("const ").append(argDeclType(arg)).append("& ").append(arg.fieldName());
        }
        return sb.toString();
    }

    private String resultParams(ActionModel action) {
        StringBuilder sb = new StringBuilder();
        for (ArgumentModel arg : action.argumentsOut) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append("const ").append(argDeclType(arg)).append("& _").append(arg.fieldName());
        }
        return sb.toString();
    }

    private String invocationArgs(ActionModel action) {
        StringBuilder sb = new StringBuilder();
        for (ArgumentModel arg : action.argumentsIn) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(arg.fieldName());
        }
        return sb.toString();
    }

    private void emitInvocationHeader(StringBuilder sb, ActionModel action, String resultType) {
        sb.append("    class Invocation {\n");
        sb.append("    public:\n");
        sb.append("        virtual ~Invocation() = default;\n");
        sb.append("        virtual ").append(resultType)
                .append(" invoke(const ::xiot::spec::ActionID& aid");
        for (ArgumentModel arg : action.argumentsIn) {
            sb.append(", const ").append(argDeclType(arg)).append("& ").append(arg.fieldName());
        }
        sb.append(") = 0;\n");
        sb.append("    };\n\n");
    }

    private void emitActionResultHeader(StringBuilder sb, ActionModel action) {
        sb.append("    class Result {\n");
        sb.append("    public:\n");
        for (ArgumentModel arg : action.argumentsOut) {
            sb.append(docComment(arg.prop.comment, "        "));
            sb.append("        ").append(argDeclType(arg)).append(" ").append(arg.fieldName()).append(" = {};\n");
        }
        sb.append("\n        Result(").append(resultParams(action)).append(");\n");
        sb.append("        explicit Result(const ::xiot::spec::ArgumentMap& result);\n");
        sb.append("        std::vector<::xiot::spec::ArgumentOperation> toArguments() const;\n");
        sb.append("    };\n\n");
    }

    private String emitActionCpp(ActionModel action) {
        String ns = namespaceOf(action.service.actionsFolder);
        boolean hasOut = !action.argumentsOut.isEmpty();
        String resultType = hasOut ? "Result" : "void";
        StringBuilder sb = new StringBuilder();
        sb.append("#include \"").append(action.className).append(".h\"\n\n");
        sb.append("#include <utility>\n\n");
        sb.append("namespace ").append(ns).append(" {\n\n");

        sb.append(action.className).append("::").append(action.className).append("()\n");
        sb.append("    : ::xiot::support::ActionControlled(IID, ::xiot::spec::ActionType(TYPE)) {\n");
        sb.append(descriptionPuts(action.descriptions, "    "));
        sb.append("}\n\n");

        sb.append("void ").append(action.className)
                .append("::doInvoke(std::shared_ptr<Invocation> invocation) {\n");
        sb.append("    invocation_ = std::move(invocation);\n");
        sb.append("}\n\n");

        // invoke(ActionOperation)
        sb.append("::xiot::spec::ActionOperation ").append(action.className)
                .append("::invoke(::xiot::spec::ActionOperation action) {\n");
        sb.append("    try {\n");
        for (ArgumentModel arg : action.argumentsIn) {
            sb.append("        ").append(argDeclType(arg)).append(" ")
                    .append(arg.fieldName()).append(" = ")
                    .append(arg.methodName()).append("(action.in());\n");
        }
        sb.append("        if (!invocation_) {\n");
        sb.append("            action.status(::xiot::spec::Status::INTERNAL_ERROR);\n");
        sb.append("            action.description(\"action invocation is null\");\n");
        sb.append("            return action;\n");
        sb.append("        }\n");
        sb.append("        try {\n");
        sb.append("            ");
        if (hasOut) {
            sb.append("const Result result = invocation_->invoke(action.aid()");
            if (!action.argumentsIn.isEmpty()) {
                sb.append(", ").append(invocationArgs(action));
            }
            sb.append(");\n");
            sb.append("            action.out(result.toArguments());\n");
        } else {
            sb.append("invocation_->invoke(action.aid()");
            if (!action.argumentsIn.isEmpty()) {
                sb.append(", ").append(invocationArgs(action));
            }
            sb.append(");\n");
        }
        sb.append("        } catch (const ::xiot::spec::IotError& e) {\n");
        sb.append("            action.status(e.status());\n");
        sb.append("            action.description(e.description());\n");
        sb.append("        } catch (const std::exception& e) {\n");
        sb.append("            action.status(::xiot::spec::Status::INTERNAL_ERROR);\n");
        sb.append("            action.description(e.what());\n");
        sb.append("        }\n");
        sb.append("    } catch (const ::xiot::spec::IotError& e) {\n");
        sb.append("        action.status(e.status());\n");
        sb.append("        action.description(e.description());\n");
        sb.append("    } catch (const std::exception& e) {\n");
        sb.append("        action.status(::xiot::spec::Status::INTERNAL_ERROR);\n");
        sb.append("        action.description(e.what());\n");
        sb.append("    }\n");
        sb.append("    return action;\n");
        sb.append("}\n\n");

        // Typed convenience invoke
        String invokeReturnType = hasOut ? action.className + "::Result" : "void";
        sb.append(invokeReturnType).append(" ").append(action.className).append("::invoke(")
                .append(invocationParams(action)).append(") {\n");
        if (hasOut) {
            sb.append("    ::xiot::spec::ActionOperation action;\n");
            emitTypedInvokeArgs(sb, action);
            sb.append("    const ::xiot::spec::ActionOperation result = this->invoke(action);\n");
            sb.append("    if (result.isNotError()) {\n");
            sb.append("        return Result(result.out());\n");
            sb.append("    }\n");
            sb.append("    throw ::xiot::spec::IotError(result.status(), result.description());\n");
        } else {
            sb.append("    ::xiot::spec::ActionOperation action;\n");
            emitTypedInvokeArgs(sb, action);
            sb.append("    const ::xiot::spec::ActionOperation result = this->invoke(action);\n");
            sb.append("    if (result.isNotError()) {\n");
            sb.append("        return;\n");
            sb.append("    }\n");
            sb.append("    throw ::xiot::spec::IotError(result.status(), result.description());\n");
        }
        sb.append("}\n\n");

        if (hasOut) {
            emitActionResultCpp(sb, action, ns);
        }

        // parse helpers
        for (ArgumentModel arg : action.argumentsIn) {
            emitActionParseHelper(sb, action, arg);
        }
        // check
        if (!action.argumentsIn.isEmpty()) {
            sb.append("void ").append(action.className)
                    .append("::check(const ::xiot::spec::ArgumentOperation* argument, int min, int max) {\n");
            sb.append("    if (argument == nullptr) {\n");
            sb.append("        throw ::xiot::spec::IotError(::xiot::spec::Status::ACTION_IN_ERROR, \"参数没有找到\");\n");
            sb.append("    }\n");
            sb.append("    const auto& values = argument->values();\n");
            sb.append("    if (static_cast<int>(values.size()) < min) {\n");
            sb.append("        throw ::xiot::spec::IotError(::xiot::spec::Status::ACTION_IN_ERROR,\n");
            sb.append("            \"参数值太少了，最少 \" + std::to_string(min) + \" 个: \" + std::to_string(argument->piid()));\n");
            sb.append("    }\n");
            sb.append("    if (static_cast<int>(values.size()) > max) {\n");
            sb.append("        throw ::xiot::spec::IotError(::xiot::spec::Status::ACTION_IN_ERROR,\n");
            sb.append("            \"参数值太多了，最多 \" + std::to_string(max) + \" 个: \" + std::to_string(argument->piid()));\n");
            sb.append("    }\n");
            sb.append("}\n\n");
        }

        sb.append("}  // namespace ").append(ns).append("\n");
        return sb.toString();
    }

    private void emitTypedInvokeArgs(StringBuilder sb, ActionModel action) {
        for (ArgumentModel arg : action.argumentsIn) {
            String fieldName = arg.fieldName();
            String indent = "    ";
            if (arg.optional()) {
                sb.append("    if (").append(fieldName).append(".has_value()) {\n");
                emitArgumentOperationPut(sb, arg, "*" + fieldName, "        ");
                sb.append("    }\n");
            } else {
                if (arg.list()) {
                    sb.append("    if (").append(fieldName).append(".empty()) {\n");
                    sb.append("        throw std::invalid_argument(\"参数").append(fieldName).append("不能为空\");\n");
                    sb.append("    }\n");
                }
                emitArgumentOperationPut(sb, arg, fieldName, indent);
            }
        }
        // Replace "action" reference: typed invoke uses this->invoke(action) where action exists.
        // emitArgumentOperationPut writes to local 'action'.
    }

    private void emitArgumentOperationPut(StringBuilder sb, ArgumentModel arg, String valueExpr, String indent) {
        String prop = arg.prop.fullName;
        if (arg.list()) {
            sb.append(indent).append("{\n");
            sb.append(indent).append("    std::vector<xiot::json::JsonValue> values;\n");
            sb.append(indent).append("    values.reserve(").append(valueExpr).append(".size());\n");
            sb.append(indent).append("    for (const auto& item : ").append(valueExpr).append(") {\n");
            sb.append(indent).append("        values.push_back(")
                    .append(toJsonExpr(arg.prop, "item")).append(");\n");
            sb.append(indent).append("    }\n");
            sb.append(indent).append("    action.inArgument(::xiot::spec::ArgumentOperation(")
                    .append(prop).append("::IID, std::move(values)));\n");
            sb.append(indent).append("}\n");
        } else {
            sb.append(indent).append("action.inArgument(::xiot::spec::ArgumentOperation(")
                    .append(prop).append("::IID, ").append(toJsonExpr(arg.prop, valueExpr)).append("));\n");
        }
    }

    private void emitActionResultCpp(StringBuilder sb, ActionModel action, String ns) {
        String cls = action.className + "::Result";
        sb.append(cls).append("::Result(").append(resultParams(action)).append(") {\n");
        for (ArgumentModel arg : action.argumentsOut) {
            String fieldName = arg.fieldName();
            if (!arg.optional()) {
                if (arg.list()) {
                    sb.append("    if (_").append(fieldName).append(".empty()) {\n");
                    sb.append("        throw std::invalid_argument(\"参数").append(fieldName).append("不能为空\");\n");
                    sb.append("    }\n");
                }
            }
            sb.append("    this->").append(fieldName).append(" = _").append(fieldName).append(";\n");
        }
        sb.append("}\n\n");

        sb.append(cls).append("::Result(const ::xiot::spec::ArgumentMap& result) {\n");
        for (ArgumentModel arg : action.argumentsOut) {
            String prop = arg.prop.fullName;
            String fieldName = arg.fieldName();
            sb.append("    {\n");
            sb.append("        const auto it = result.find(").append(prop).append("::IID);\n");
            sb.append("        if (it != result.end()) {\n");
            sb.append("            const auto& values = it->second.values();\n");
            if (arg.list()) {
                sb.append("            std::vector<").append(baseType(arg.prop)).append("> parsed;\n");
                sb.append("            parsed.reserve(values.size());\n");
                sb.append("            for (const auto& item : values) {\n");
                sb.append("                parsed.push_back(").append(parseExpr(arg.prop, "item")).append(");\n");
                sb.append("            }\n");
                sb.append("            ").append(fieldName).append(" = std::move(parsed);\n");
            } else {
                sb.append("            if (!values.empty()) {\n");
                sb.append("                ").append(fieldName).append(" = ")
                        .append(parseExpr(arg.prop, "values.front()")).append(";\n");
                sb.append("            }\n");
            }
            sb.append("        }\n");
            sb.append("    }\n");
        }
        sb.append("}\n\n");

        sb.append("std::vector<::xiot::spec::ArgumentOperation> ").append(cls)
                .append("::toArguments() const {\n");
        sb.append("    std::vector<::xiot::spec::ArgumentOperation> arguments;\n");
        for (ArgumentModel arg : action.argumentsOut) {
            String prop = arg.prop.fullName;
            String fieldName = arg.fieldName();
            String indent = "    ";
            if (arg.optional()) {
                sb.append("    if (").append(fieldName).append(".has_value()) {\n");
                indent = "        ";
            }
            if (arg.list()) {
                sb.append(indent).append("{\n");
                sb.append(indent).append("    std::vector<xiot::json::JsonValue> values;\n");
                sb.append(indent).append("    values.reserve(");
                if (arg.optional()) {
                    sb.append(fieldName).append("->size());\n");
                } else {
                    sb.append(fieldName).append(".size());\n");
                }
                sb.append(indent).append("    for (const auto& item : ");
                sb.append(arg.optional() ? "(*" + fieldName + ")" : fieldName).append(") {\n");
                sb.append(indent).append("        values.push_back(")
                        .append(toJsonExpr(arg.prop, "item")).append(");\n");
                sb.append(indent).append("    }\n");
                sb.append(indent).append("    arguments.emplace_back(").append(prop)
                        .append("::IID, std::move(values));\n");
                sb.append(indent).append("}\n");
            } else {
                String valueExpr = arg.optional() ? "*" + fieldName : fieldName;
                sb.append(indent).append("arguments.emplace_back(").append(prop)
                        .append("::IID, ").append(toJsonExpr(arg.prop, valueExpr)).append(");\n");
            }
            if (arg.optional()) {
                sb.append("    }\n");
            }
        }
        sb.append("    return arguments;\n");
        sb.append("}\n\n");
    }

    private void emitActionParseHelper(StringBuilder sb, ActionModel action, ArgumentModel arg) {
        String prop = arg.prop.fullName;
        sb.append(argDeclType(arg)).append(" ").append(action.className).append("::")
                .append(arg.methodName()).append("(const ::xiot::spec::ArgumentMap& argument) {\n");
        sb.append("    const auto it = argument.find(").append(prop).append("::IID);\n");
        sb.append("    const ::xiot::spec::ArgumentOperation* _arg = it == argument.end() ? nullptr : &it->second;\n");
        if (arg.optional()) {
            sb.append("    if (_arg == nullptr || _arg->values().empty()) {\n");
            sb.append("        return std::nullopt;\n");
            sb.append("    }\n");
        }
        sb.append("    check(_arg, ").append(arg.min).append(", ").append(arg.max).append(");\n");
        if (arg.list()) {
            sb.append("    std::vector<").append(baseType(arg.prop)).append("> values;\n");
            sb.append("    values.reserve(_arg->values().size());\n");
            sb.append("    for (const auto& x : _arg->values()) {\n");
            sb.append("        values.push_back(").append(parseExpr(arg.prop, "x")).append(");\n");
            sb.append("    }\n");
            sb.append("    return values;\n");
        } else {
            sb.append("    const auto& values = _arg->values();\n");
            sb.append("    return ").append(parseExpr(arg.prop, "values.front()")).append(";\n");
        }
        sb.append("}\n\n");
    }

    // ====================================================================
    // Event
    // ====================================================================

    private String emitEventHeader(EventModel event) {
        String guard = includeGuard(event.service.eventsFolder, event.className);
        StringBuilder sb = new StringBuilder();
        sb.append(headerPrologue(guard,
                "#include <cstdint>\n"
                        + "#include <map>\n"
                        + "#include <memory>\n"
                        + "#include <optional>\n"
                        + "#include <stdexcept>\n"
                        + "#include <string>\n"
                        + "#include <vector>\n\n"
                        + "#include \"xiot/json/Json.h\"\n"
                        + "#include \"xiot/spec/Instance.h\"\n"
                        + "#include \"xiot/spec/Operation.h\"\n"
                        + "#include \"xiot/spec/Urn.h\"\n"
                        + "#include \"xiot/spec/Xid.h\"\n"
                        + "#include \"xiot/support/Controlled.h\"\n\n"
                        + "#include \"../../CppSupport.h\"\n"));
        Set<String> includedProps = new LinkedHashSet<>();
        for (ArgumentModel arg : event.arguments) {
            if (includedProps.add(arg.prop.className)) {
                sb.append("#include \"../properties/").append(arg.prop.className).append(".h\"\n");
            }
        }
        String ns = namespaceOf(event.service.eventsFolder);
        sb.append("\nnamespace ").append(ns).append(" {\n\n");
        sb.append(docComment(event.comment, ""));
        sb.append("class ").append(event.className)
                .append(" : public ::xiot::support::EventControlled {\n");
        sb.append("public:\n");
        sb.append("    static constexpr int IID = ").append(event.event.iid()).append(";\n");
        sb.append("    static constexpr const char* TYPE = ").append(cppString(event.eventType)).append(";\n\n");
        sb.append("    explicit ").append(event.className).append("(int siid);\n\n");
        sb.append("    void trigger(const std::string& _deviceId");
        if (!event.arguments.isEmpty()) {
            sb.append(", ").append(invocationParams(event.arguments));
        }
        sb.append(");\n\n");
        sb.append("private:\n");
        sb.append("    int siid_ = 0;\n");
        if (!event.arguments.isEmpty()) {
            sb.append("    std::vector<::xiot::spec::ArgumentOperation> toArguments(")
                    .append(invocationParams(event.arguments)).append(") const;\n");
        }
        sb.append("};\n\n");
        sb.append("}  // namespace ").append(ns).append("\n");
        sb.append(headerEpilogue(guard));
        return sb.toString();
    }

    private String invocationParams(List<ArgumentModel> args) {
        StringBuilder sb = new StringBuilder();
        for (ArgumentModel arg : args) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append("const ").append(argDeclType(arg)).append("& ").append(arg.fieldName());
        }
        return sb.toString();
    }

    private String emitEventCpp(EventModel event) {
        String ns = namespaceOf(event.service.eventsFolder);
        StringBuilder sb = new StringBuilder();
        sb.append("#include \"").append(event.className).append(".h\"\n\n");
        sb.append("namespace ").append(ns).append(" {\n\n");
        sb.append(event.className).append("::").append(event.className).append("(int siid)\n");
        sb.append("    : ::xiot::support::EventControlled(IID, ::xiot::spec::EventType(TYPE)), siid_(siid) {\n");
        sb.append(descriptionPuts(event.descriptions, "    "));
        sb.append("}\n\n");

        sb.append("void ").append(event.className).append("::trigger(const std::string& _deviceId");
        if (!event.arguments.isEmpty()) {
            sb.append(", ").append(invocationParams(event.arguments));
        }
        sb.append(") {\n");
        if (!event.arguments.isEmpty()) {
            sb.append("    const std::vector<::xiot::spec::ArgumentOperation> args = toArguments(")
                    .append(invocationArgs(event.arguments)).append(");\n");
        } else {
            sb.append("    const std::vector<::xiot::spec::ArgumentOperation> args;\n");
        }
        sb.append("    const ::xiot::spec::EventID eventId(_deviceId, siid_, IID);\n");
        sb.append("    for (const auto& entry : observers) {\n");
        sb.append("        if (entry.second) {\n");
        sb.append("            entry.second(eventId, args);\n");
        sb.append("        }\n");
        sb.append("    }\n");
        sb.append("}\n\n");

        if (!event.arguments.isEmpty()) {
            sb.append("std::vector<::xiot::spec::ArgumentOperation> ")
                    .append(event.className).append("::toArguments(")
                    .append(invocationParams(event.arguments)).append(") const {\n");
            sb.append("    std::vector<::xiot::spec::ArgumentOperation> arguments;\n");
            for (ArgumentModel arg : event.arguments) {
                String prop = arg.prop.fullName;
                String fieldName = arg.fieldName();
                String indent = "    ";
                if (arg.optional()) {
                    sb.append("    if (").append(fieldName).append(".has_value()) {\n");
                    indent = "        ";
                } else {
                    if (arg.list()) {
                        sb.append("    if (").append(fieldName).append(".empty()) {\n");
                        sb.append("        throw std::invalid_argument(\"参数").append(fieldName).append("不能为空\");\n");
                        sb.append("    }\n");
                    }
                }
                if (arg.list()) {
                    sb.append(indent).append("{\n");
                    sb.append(indent).append("    std::vector<xiot::json::JsonValue> values;\n");
                    sb.append(indent).append("    values.reserve(");
                    sb.append(arg.optional() ? fieldName + "->size()" : fieldName + ".size()").append(");\n");
                    sb.append(indent).append("    for (const auto& item : ")
                            .append(arg.optional() ? "(*" + fieldName + ")" : fieldName).append(") {\n");
                    sb.append(indent).append("        values.push_back(")
                            .append(toJsonExpr(arg.prop, "item")).append(");\n");
                    sb.append(indent).append("    }\n");
                    sb.append(indent).append("    arguments.emplace_back(").append(prop)
                            .append("::IID, std::move(values));\n");
                    sb.append(indent).append("}\n");
                } else {
                    String valueExpr = arg.optional() ? "*" + fieldName : fieldName;
                    sb.append(indent).append("arguments.emplace_back(").append(prop)
                            .append("::IID, ").append(toJsonExpr(arg.prop, valueExpr)).append(");\n");
                }
                if (arg.optional()) {
                    sb.append("    }\n");
                }
            }
            sb.append("    return arguments;\n");
            sb.append("}\n\n");
        }

        sb.append("}  // namespace ").append(ns).append("\n");
        return sb.toString();
    }

    private String invocationArgs(List<ArgumentModel> args) {
        StringBuilder sb = new StringBuilder();
        for (ArgumentModel arg : args) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(arg.fieldName());
        }
        return sb.toString();
    }
}
