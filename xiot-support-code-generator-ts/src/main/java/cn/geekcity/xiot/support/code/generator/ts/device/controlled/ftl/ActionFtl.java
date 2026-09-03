package cn.geekcity.xiot.support.code.generator.ts.device.controlled.ftl;

import cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device.AbstractActionFtl;
import cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device.AbstractArgument;
import cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device.AbstractPropertyFtl;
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

    /**
     * TypeScript 参数声明，如: foo: FooValue, bars: number[]
     */
    private String declaration(List<AbstractArgument> list) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);

            sb.append(a.instanceName()).append(a.list() ? "s" : "").append(": ");

            if (a.hasMember()) {
                sb.append(a.className()).append("Value");
            } else {
                sb.append(a.tsFormat());
            }
            if (a.list()) {
                sb.append("[]");
            }

            if (i + 1 < list.size()) {
                sb.append(", ");
            }
        }

        return sb.toString();
    }

    public String argumentsInForDefinition() {
        return declaration(argumentsIn());
    }

    public String argumentsOutForDefinition() {
        return declaration(argumentsOut());
    }

    public String argumentsInForInvoke() {
        return argumentsInForDefinition();
    }

    private String[] comments(List<AbstractArgument> list) {
        String[] comments = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);
            comments[i] = a.instanceName() + (a.list() ? "s " : " ")
                + a.comment() + (a.list() ? "列表" : "");
        }

        return comments;
    }

    public String[] argumentsInForDefinitionComments() {
        return comments(argumentsIn());
    }

    public String[] argumentsOutForDefinitionComments() {
        return comments(argumentsOut());
    }

    public String[] argumentsInForInvokeComments() {
        return comments(argumentsIn());
    }

    /**
     * 参数名列表，如: foo, bars
     *
     * @return 参数名列表字符串
     */
    public String argumentsInForCall() {
        StringBuilder sb = new StringBuilder();

        List<AbstractArgument> list = argumentsIn();
        for (int i = 0; i < list.size(); i++) {
            AbstractArgument a = list.get(i);
            sb.append(a.instanceName()).append(a.list() ? "s" : "");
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
