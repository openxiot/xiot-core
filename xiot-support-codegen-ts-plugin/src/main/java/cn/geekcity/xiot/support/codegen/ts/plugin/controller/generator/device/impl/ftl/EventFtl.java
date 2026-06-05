package cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl.ftl;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractArgument;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractEventFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.List;

public class EventFtl extends AbstractEventFtl {

    public EventFtl(Event event, List<AbstractPropertyFtl> properties, String folder, boolean repeatedConflict) {
        super(event, properties, folder, repeatedConflict);
    }

    public String argumentsInForEvent() {
        StringBuilder sb = new StringBuilder();

        List<AbstractArgument> list = arguments();
        if (list.isEmpty()) {
            return "null";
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
    protected AbstractArgument newArgumentFtl(Property<?> property, String folder, boolean repeatedConflict, int min, int max) {
        return new ArgumentFtl(property, folder, repeatedConflict, min, max);
    }
}
