package cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl.ftl;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractActionFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractArgument;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.List;

public class ActionFtl extends AbstractActionFtl {

    public ActionFtl(Action action, List<AbstractPropertyFtl> properties, String folder, boolean repeatedConflict) {
        super(action, properties, folder, repeatedConflict);
    }

    @Override
    protected AbstractArgument newArgumentFtl(Property<?> property, String folder, boolean repeatedConflict, int min, int max) {
        return new ArgumentFtl(property, folder, repeatedConflict, min, max);
    }

    public String argumentsInForInvoke() {
        StringBuilder sb = new StringBuilder();

        List<AbstractArgument> list = argumentsIn();
        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);

            if (a.list()) {
                sb.append(a.instanceName()).append("s");
                sb.append(": ");
                if (a.hasMember()) {
                    sb.append(a.className()).append("Value");
                } else {
                    sb.append(a.tsFormat());
                }
                sb.append("[]");
            } else {
                sb.append(a.instanceName());
                sb.append(": ");
                if (a.hasMember()) {
                    sb.append(a.className()).append("Value");
                } else {
                    sb.append(a.tsFormat());
                }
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
