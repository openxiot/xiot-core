package cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.code.generator.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class AbstractEventFtl extends SourceFtl {

    protected final Event event;
    protected final Map<Integer, AbstractPropertyFtl> properties;
    protected final boolean repeatedConflict;

    public AbstractEventFtl(Event event, List<AbstractPropertyFtl> properties, String relativePath, Supplier<String> parentPath, boolean repeatedConflict) {
        super(parentPath);

        this.event = event;
        this.repeatedConflict = repeatedConflict;
        this.properties = properties.stream().collect(Collectors.toMap(AbstractPropertyFtl::iid, Function.identity()));

        this.relativeFolders = Arrays.stream(relativePath.replace("-", "").split("/")).collect(Collectors.toList());
        this.relativeFolders.add("events");
    }

    public String packageName() {
        List<String> folders = new ArrayList<>();
        folders.addAll(parentFolders);
        folders.addAll(relativeFolders);
        return String.join(".", folders);
    }

    protected String getTypeName() {
        return this.repeatedConflict ? event.type().name() + event.iid() : event.type().name();
    }

    public String fileName() {
        return SpecTypeUtils.getFileName(event.type().type(), this.getTypeName(), event.type().version());
    }

    public String className() {
        return SpecTypeUtils.getClassName(event.type().type(), this.getTypeName(), event.type().version());
    }

    public String instanceName() {
        return SpecTypeUtils.getInstanceName(event.type().type(), this.getTypeName());
    }

    public int iid() {
        return event.iid();
    }

    public String eventType() {
        return event.type().toString();
    }

    public List<AbstractArgument> arguments() {
        return arguments(event.arguments());
    }

    protected abstract AbstractArgument newArgumentFtl(Property<?> property, String folder, boolean repeatedConflict, int min, int max);

    private List<AbstractArgument> arguments(Map<Integer, Argument> arguments) {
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

    public String observer() {
        List<AbstractArgument> arguments = arguments();

        if (arguments.isEmpty()) {
            return "() => void";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("(");
        for (int i = 0; i < arguments.size(); i++) {
            AbstractArgument a = arguments.get(i);

            String argumentType = (a.property().format() == DataFormat.COMBINATION) ? a.className() + "Value" : a.tsFormat();

            if (a.list()) {
                argumentType = argumentType + "[]";
            }
            if (a.min() == 0) {
                argumentType = argumentType + " | null";
            }

            sb.append(a.instanceName()).append(a.list() ? "s" : "").append(": ").append(argumentType);

            if (i + 1 < arguments.size()) {
                sb.append(", ");
            }
        }
        sb.append(") => void");

        return sb.toString();
    }

    public List<DescriptionFtl> descriptions() {
        return DescriptionFtl.from(event.description());
    }

    public String comment() {
        String comment = event.description().get("zh-CN");
        if (comment == null || comment.trim().isEmpty()) {
            comment = event.description().get("en-US");
        }

        return comment;
    }
}
