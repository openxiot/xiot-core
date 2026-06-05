package cn.geekcity.xiot.support.code.generator.python.device.controller.ftl;

import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractActionFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractArgument;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.List;
import java.util.function.Supplier;

public class ActionFtl extends AbstractActionFtl {

    public ActionFtl(
            Action action,
            List<AbstractPropertyFtl> properties,
            String relativePath,
            Supplier<String> parentPath,
            boolean repeatedConflict
    ) {
        super(action, properties, relativePath, parentPath, repeatedConflict);
    }

    @Override
    protected AbstractArgument newArgumentFtl(Property<?> property, String relativePath, boolean repeatedConflict, int min, int max) {
        return new ArgumentFtl(property, relativePath, getParentPath(), repeatedConflict, min, max);
    }

    public String argumentsInForInvoke() {
        StringBuilder sb = new StringBuilder();

        List<AbstractArgument> list = argumentsIn();
        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);

            if (a.list()) {
                sb.append(a.instanceName()).append("s").append(": ");

                sb.append("Optional[");

                sb.append("list[");
                if (a.hasMember()) {
                    sb.append(a.className()).append("Value");
                } else {
                    sb.append(a.pythonFormat());
                }
                sb.append("]");

                sb.append("]");
            } else {
                sb.append(a.instanceName()).append(": ");

                sb.append("Optional[");

                if (a.hasMember()) {
                    sb.append(a.className()).append("Value");
                } else {
                    sb.append(a.pythonFormat());
                }

                sb.append("]");
            }

            if (i + 1 < list.size()) {
                sb.append(", ");
            }
        }

        return sb.toString();
    }

    public String[] argumentsInForInvokeComments() {
        List<AbstractArgument> list = argumentsIn();
        String[] comments = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);
            comments[i] = "@param "
                + a.instanceName() + (a.list() ? "s " : " ")
                + a.comment() + (a.list() ? "列表" : "");
        }

        return comments;
    }
}
