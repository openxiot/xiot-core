package cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.code.generator.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.constant.Spec;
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

    public String tsFormat() {
        switch (property.format()) {
            case BOOL:
                return "boolean";

            case UINT8:
            case UINT16:
            case UINT32:
            case INT8:
            case INT16:
            case INT32:
            case INT64:
            case TIMESTAMP:
            case BITMAP8:
            case BITMAP16:
            case BITMAP32:
            case FLOAT:
                return "number";

            case STRING:
            case HEX:
            case TLV8:
                return "string";

            case COMBINATION:
                return "any";

            case ARRAY:
                return "any[]";

            default:
                return "unknown";
        }
    }

    public boolean combination() {
        return property.format() == DataFormat.COMBINATION;
    }

    /**
     * TS 运行时的 DataFormat 没有 ARRAY 类型，ARRAY 类型的属性不支持生成。
     *
     * @return true 表示该属性支持生成，false 表示不支持
     */
    public boolean supported() {
        return property.format() != DataFormat.ARRAY;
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
                return Boolean.parseBoolean(property.defaultValue().rawValue().toString()) ? "true" : "false";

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

