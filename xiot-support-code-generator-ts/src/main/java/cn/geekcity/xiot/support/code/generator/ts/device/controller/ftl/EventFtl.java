package cn.geekcity.xiot.support.code.generator.ts.device.controller.ftl;

import cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device.AbstractArgument;
import cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device.AbstractEventFtl;
import cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device.AbstractPropertyFtl;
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

    /**
     * 回调时传给 observer 的参数名列表，如: foo, bars; 无参数时返回空串。
     *
     * @return 参数名列表字符串，无参数时返回空串
     */
    public String argumentsInForEvent() {
        StringBuilder sb = new StringBuilder();

        List<AbstractArgument> list = arguments();
        if (list.isEmpty()) {
            return "";
        }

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
