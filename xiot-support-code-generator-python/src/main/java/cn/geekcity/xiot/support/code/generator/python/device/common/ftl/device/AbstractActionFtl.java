package cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device;

import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.code.generator.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class AbstractActionFtl extends SourceFtl {

    protected final Action action;
    protected final Map<Integer, AbstractPropertyFtl> properties;
    protected final boolean repeatedConflict;

    public AbstractActionFtl(Action action, List<AbstractPropertyFtl> properties, String relativePath, Supplier<String> parentPath, boolean repeatedConflict) {
        super(parentPath);

        this.action = action;
        this.repeatedConflict = repeatedConflict;
        this.properties = properties.stream().collect(Collectors.toMap(AbstractPropertyFtl::iid, Function.identity()));

        this.relativeFolders = Arrays.stream(relativePath.replace("-", "").split("/")).collect(Collectors.toList());
        this.relativeFolders.add("actions");
    }

    public String packageName() {
        List<String> folders = new ArrayList<>();
        folders.addAll(parentFolders);
        folders.addAll(relativeFolders);
        return String.join(".", folders);
    }

    protected String getTypeName() {
        return this.repeatedConflict ? action.type().name() + action.iid() : action.type().name();
    }

    public String fileName() {
        return SpecTypeUtils.getFileName(action.type().type(), this.getTypeName(), action.type().version());
    }

    public String className() {
        return SpecTypeUtils.getClassName(action.type().type(), this.getTypeName(), action.type().version());
    }

    public String instanceName() {
        return SpecTypeUtils.getInstanceName(action.type().type(), this.getTypeName());
    }

    public int iid() {
        return action.iid();
    }

    public String actionType() {
        return action.type().toString();
    }

    public List<AbstractArgument> argumentsIn() {
        return arguments(action.in());
    }

    public boolean hasArgumentsIn() {
        return !this.argumentsIn().isEmpty();
    }

    public List<AbstractArgument> argumentsOut() {
        return arguments(action.out());
    }

    public boolean hasArgumentsOut() {
        return !this.argumentsOut().isEmpty();
    }

    protected abstract AbstractArgument newArgumentFtl(Property<?> property, String folder, boolean repeatedConflict, int min, int max);

    protected List<AbstractArgument> arguments(Map<Integer, Argument> arguments) {
        List<AbstractArgument> list = new ArrayList<>();

        arguments.forEach((iid, a) -> {
            AbstractPropertyFtl p = properties.get(iid);
            if (p != null) {
                list.add(newArgumentFtl(p.property(), p.folder(), p.repeatedConflict, a.minRepeat(), a.maxRepeat()));
            } else {
                System.out.println("error, argument not found: " + iid);
            }
        });

        return list;
    }

    public List<DescriptionFtl> descriptions() {
        return DescriptionFtl.from(action.description());
    }

    public String comment() {
        String comment = action.description().get("zh-CN");
        if (comment == null || comment.trim().isEmpty()) {
            comment = action.description().get("en-US");
        }

        return comment;
    }
}
