package cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.code.generator.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class AbstractPropertyFtl extends SourceFtl {

    protected final String folder;
    protected final Property<?> property;
    // 同一个service下出现相同名称的属性时，这里会为true
    protected boolean repeatedConflict;

    public AbstractPropertyFtl(Property<?> property, String relativePath, Supplier<String> parentPath, boolean repeatedConflict) {
        super(parentPath);

        this.repeatedConflict = repeatedConflict;
        this.folder = relativePath;
        this.property = property;

        this.relativeFolders = Arrays.stream(relativePath.replace("-", "").split("/")).collect(Collectors.toList());
        this.relativeFolders.add("properties");
    }

    public Property<?> property() {
        return property;
    }

    public String folder() {
        return folder;
    }

    public List<Integer> members() {
        return property.members();
    }

    public String packageName() {
        List<String> folders = new ArrayList<>();
        folders.addAll(parentFolders);
        folders.addAll(relativeFolders);
        return String.join(".", folders);
    }

    protected String getTypeName() {
        return this.repeatedConflict ? property.type().name() + property.iid() : property.type().name();
    }

    public String fileName() {
        String name = SpecTypeUtils.getFileName(property.type().type(), this.getTypeName(), property.type().version());
        if (Character.isDigit(name.charAt(0))) {
            return "x_" + name;
        }

        return name;
    }

    public String className() {
        String name = SpecTypeUtils.getClassName(property.type().type(), this.getTypeName(), property.type().version());
        if (Character.isDigit(name.charAt(0))) {
            return "x_" + name;
        }

        return name;
    }

    public String instanceName() {
        String name = SpecTypeUtils.getInstanceName(property.type().type(), this.getTypeName());
        if (Character.isDigit(name.charAt(0))) {
            return "x_" + name;
        }

        return name;
    }

    public int iid() {
        return property.iid();
    }

    public String propertyType() {
        return property.type().toString();
    }

    public String pythonFormat() {
        switch (property.format()) {
            case BOOL:
                return "bool";

            case UINT8:
            case UINT16:
            case INT8:
            case INT16:
            case INT32:
                return "int";

            case UINT32:
            case INT64:
            case TIMESTAMP:
            case BITMAP8:
            case BITMAP16:
            case BITMAP32:
                return "int";

            case FLOAT:
                return "float";

            case STRING:
            case HEX:
            case TLV8:
                return "str";

            case COMBINATION:
                return "dict";

            case ARRAY:
                return "list";

            default:
                return "unknown";
        }
    }

    public boolean combination() {
        return property.format() == DataFormat.COMBINATION;
    }

    public String dataFormat() {
        return property.format().name();
    }

    public boolean writable() {
        return property.writable();
    }

    public boolean readable() {
        return property.readable();
    }

    public boolean notifiable() {
        return property.notifiable();
    }

    public boolean argument() {
        return property.argument();
    }

    public boolean scene() {
        return property.scene();
    }

    public boolean timedWrite() {
        return property.timedWrite();
    }

    public boolean hasDefaultValue() {
        return property.defaultValue() != null;
    }

    public String defaultValue() {
        switch (property.format()) {
            case BOOL:
                return  Boolean.parseBoolean(property.defaultValue().rawValue().toString()) ? "True" : "False";

            case STRING:
            case HEX:
            case TLV8:
                return "\"" + property.defaultValue().rawValue().toString() + "\"";

            default:
                return property.defaultValue().rawValue().toString();
        }
    }

    public List<DescriptionFtl> descriptions() {
        return DescriptionFtl.from(property.description());
    }

    public String valueListLiteral(ValueDefinition<?> definition) {
        Object raw = definition.value().rawValue();
        if (raw instanceof Boolean) {
            return ((Boolean) raw) ? "True" : "False";
        }
        if (raw instanceof String) {
            return "\"" + raw + "\"";
        }
        return String.valueOf(raw);
    }

    public List<String> valueListLiterals() {
        List<String> literals = new ArrayList<>();
        if (!(property.constraintValue() instanceof ValueList)) {
            return literals;
        }
        for (ValueDefinition<?> definition : ((ValueList<?>) property.constraintValue()).values()) {
            literals.add(valueListLiteral(definition));
        }
        return literals;
    }

    public String comment() {
        String comment = property.description().get("zh-CN");
        if (comment == null || comment.trim().isEmpty()) {
            comment = property.description().get("en-US");
        }

        return comment;
    }

    public String constraintType() {
        if (property.constraintValue() == null) {
            return "";
        }

        if (property.constraintValue() instanceof ValueList) {
            return Spec.VALUE_LIST;
        } else if (property.constraintValue() instanceof ValueRange) {
            return Spec.VALUE_RANGE;
        } else if (property.constraintValue() instanceof ValueLength) {
            return Spec.VALUE_LENGTH;
        }

        return "";
    }
}

