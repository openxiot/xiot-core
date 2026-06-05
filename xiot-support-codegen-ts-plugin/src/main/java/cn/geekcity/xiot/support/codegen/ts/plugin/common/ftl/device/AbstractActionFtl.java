package cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractActionFtl {

    protected final Action action;
    protected final Map<Integer, AbstractPropertyFtl> properties;
    protected final List<String> jsFolders;
    protected final boolean repeatedConflict;

    public AbstractActionFtl(Action action, List<AbstractPropertyFtl> properties, String folder, boolean repeatedConflict) {
        this.action = action;
        this.repeatedConflict = repeatedConflict;
        this.properties = properties.stream().collect(Collectors.toMap(AbstractPropertyFtl::iid, Function.identity()));
        this.jsFolders = Arrays.stream(folder.replaceAll("-", "").split("/")).collect(Collectors.toList());
        this.jsFolders.add("actions");
    }

    public String packageName() {
        return String.join("/", jsFolders);
    }

    protected String getTypeName() {
        return this.repeatedConflict ? action.type().name() + action.iid() : action.type().name();
    }

    public String className() {
        return SpecTypeUtils.getClassName(this.getTypeName(), action.type().version());
    }

    public String instanceName() {
        return SpecTypeUtils.getInstanceName(this.getTypeName());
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

    public List<AbstractArgument> argumentsAll() {
        return arguments(action.in(), action.out());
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

    protected List<AbstractArgument> arguments(Map<Integer, Argument> a, Map<Integer, Argument> b) {
        Map<Integer, Argument> arguments = new HashMap<>();

        arguments.putAll(a);
        arguments.putAll(b);

        return arguments(arguments);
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
