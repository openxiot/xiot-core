package cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl.ftl;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractActionFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractEventFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractServiceFtl;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;

import java.util.List;

public class ServiceFtl extends AbstractServiceFtl {

    public ServiceFtl(Service service, String folder, boolean repeatedConflict) {
        super(service, folder, repeatedConflict);
    }

    @Override
    protected AbstractPropertyFtl newPropertyFtl(Property<?> property, String folder, boolean repeatedConflict) {
        return new PropertyFtl(property, folder, repeatedConflict);
    }

    @Override
    protected AbstractActionFtl newActionFtl(Action action, List<AbstractPropertyFtl> properties, String folder, boolean repeatedConflict) {
        return new ActionFtl(action, properties, folder, repeatedConflict);
    }

    @Override
    protected AbstractEventFtl newEventFtl(Event event, List<AbstractPropertyFtl> properties, String folder, boolean repeatedConflict) {
        return new EventFtl(event, properties, folder, repeatedConflict);
    }

}
