package cn.geekcity.xiot.support.code.generator.python.device.common.ftl.group;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.code.generator.common.utils.SpecTypeUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractPropertyGroupFtl {

    protected final String folder;
    protected final Property<?> property;
    protected List<String> javaFolders;

    public AbstractPropertyGroupFtl(Property<?> property, String folder) {
        this.property = property;
        this.folder = folder;

        String[] list = folder.split("src/main/java/");
        if (list.length == 2) {
            String str = list[1].replace("-", "");
            javaFolders = Arrays.stream(str.split("/")).collect(Collectors.toList());
        }

//        this.repeatedConflict = repeatedConflict;
//        this.folder = folder;
//        this.property = property;
//        this.javaFolders = Arrays.stream(folder.replaceAll("-", "").split("/")).collect(Collectors.toList());
//        this.javaFolders.add("properties");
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
        return String.join(".", javaFolders);
    }

    protected String getTypeName() {
        return property.type().name();
    }

    public String className() {
        return SpecTypeUtils.getClassName(property.type());
    }

    public String instanceName() {
        return SpecTypeUtils.getInstanceName(property.type().type(), this.getTypeName());
    }

    public int iid() {
        return property.iid();
    }

    public String propertyType() {
        return property.type().toString();
    }

    public String javaFormat() {
        return property.format().geJavaClassName();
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

