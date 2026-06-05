package cn.geekcity.xiot.support.code.generator.python.device.controlled.ftl;

import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractArgument;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractEventFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.List;
import java.util.function.Supplier;

public class EventFtl extends AbstractEventFtl {

    public EventFtl(
            Event event,
            List<AbstractPropertyFtl> properties,
            String relativePath,
            Supplier<String> parentPath,
            boolean repeatedConflict
    ) {
        super(event, properties, relativePath, parentPath, repeatedConflict);
    }

    public String argumentsInForDefinition() {
        StringBuilder sb = new StringBuilder();

        List<AbstractArgument> list = arguments();
        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);

            if (a.list()) {
                sb.append("List<");
                if (!a.members().isEmpty()) {
                    sb.append(a.className()).append(".").append("Value");
                } else {
                    sb.append(a.pythonFormat());
                }
                sb.append(">")
                    .append(" ")
                    .append(a.instanceName()).append("s");
            } else {
                if (!a.members().isEmpty()) {
                    sb.append(a.className()).append(".").append("Value");
                } else {
                    sb.append(a.pythonFormat());
                }

                sb.append(" ").append(a.instanceName());
            }

            if (i + 1 < list.size()) {
                sb.append(", ");
            }
        }

        return sb.toString();
    }

    public String[] argumentsInForDefinitionComments() {
        List<AbstractArgument> list = arguments();
        String[] comments = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);
            comments[i] = "@param "
                + a.instanceName() + (a.list() ? "s " : " ")
                + a.comment() + (a.list() ? "列表" : "");
        }

        return comments;
    }

    public Object argumentsInForCall() {
        StringBuilder sb = new StringBuilder();

        List<AbstractArgument> list = arguments();
        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);

            if (a.list()) {
                sb.append(a.instanceName()).append("s");
            } else {
                sb.append(a.instanceName());
            }

            if (i + 1 < list.size()) {
                sb.append(", ");
            }
        }

        return sb.toString();
    }

    @Override
    protected AbstractArgument newArgumentFtl(Property<?> property, String relativePath, boolean repeatedConflict, int min, int max) {
        return new ArgumentFtl(property, relativePath, getParentPath(), repeatedConflict, min, max);
    }
}
