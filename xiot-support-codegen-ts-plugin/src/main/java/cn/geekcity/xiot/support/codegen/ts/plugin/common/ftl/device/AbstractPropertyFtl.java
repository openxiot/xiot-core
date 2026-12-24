package cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractPropertyFtl {

    protected final String folder;
    protected final Property<?> property;
    protected final List<String> jsFolders;
    // 同一个service下出现相同名称的属性时，这里会为true
    protected boolean repeatedConflict;

    public AbstractPropertyFtl(Property<?> property, String folder, boolean repeatedConflict) {
        this.repeatedConflict = repeatedConflict;
        this.folder = folder;
        this.property = property;
        this.jsFolders = Arrays.stream(folder.replaceAll("-", "").split("/")).collect(Collectors.toList());
        this.jsFolders.add("properties");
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
        return String.join("/", jsFolders);
    }

    protected String getTypeName() {
        return this.repeatedConflict ? property.type().name() + property.iid() : property.type().name();
    }

    public String className() {
        return SpecTypeUtils.getClassName(this.getTypeName(), property.type().version());
    }

    public String instanceName() {
        return SpecTypeUtils.getInstanceName(this.getTypeName());
    }

    public int iid() {
        return property.iid();
    }

    public String propertyType() {
        return property.type().toString();
    }

    public String tsFormat() {
        String format = property.format().geJavaClassName();
        switch (format) {
            case "Integer":
            case "Long":
            case "Double":
                return "Number";

//            case "String":
//                return "string";
//
//            case "Boolean":
//                return "boolean";

            default:
                return format;
        }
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

