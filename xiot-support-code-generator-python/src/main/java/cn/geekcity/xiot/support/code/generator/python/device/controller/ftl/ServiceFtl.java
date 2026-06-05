package cn.geekcity.xiot.support.code.generator.python.device.controller.ftl;

import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractActionFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractEventFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractServiceFtl;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;

import java.util.List;
import java.util.function.Supplier;

public class ServiceFtl extends AbstractServiceFtl {

    public ServiceFtl(
            Service service,
            String relativePath,
            Supplier<String> parentPath,
            boolean repeatedConflict
    ) {
        super(service, relativePath, parentPath, repeatedConflict);
    }

    @Override
    protected AbstractPropertyFtl newPropertyFtl(Property<?> property, String relativePath, boolean repeatedConflict) {
        return new PropertyFtl(property, relativePath, getParentPath(), repeatedConflict);
    }

    @Override
    protected AbstractActionFtl newActionFtl(Action action, List<AbstractPropertyFtl> properties, String relativePath, boolean repeatedConflict) {
        return new ActionFtl(action, properties, relativePath, getParentPath(), repeatedConflict);
    }

    @Override
    protected AbstractEventFtl newEventFtl(Event event, List<AbstractPropertyFtl> properties, String relativePath, boolean repeatedConflict) {
        return new EventFtl(event, properties, relativePath, getParentPath(), repeatedConflict);
    }

}
