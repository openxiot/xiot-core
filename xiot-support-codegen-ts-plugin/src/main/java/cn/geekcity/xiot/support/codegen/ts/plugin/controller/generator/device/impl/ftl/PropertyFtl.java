package cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl.ftl;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.spec.instance.Property;

public class PropertyFtl extends AbstractPropertyFtl {

    public PropertyFtl(Property<?> property, String folder, boolean repeatedConflict) {
        super(property, folder, repeatedConflict);
    }

}
