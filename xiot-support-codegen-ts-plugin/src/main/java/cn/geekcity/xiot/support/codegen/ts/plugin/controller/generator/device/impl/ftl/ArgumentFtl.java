package cn.geekcity.xiot.support.codegen.ts.plugin.controller.generator.device.impl.ftl;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device.AbstractArgument;
import cn.geekcity.xiot.spec.instance.Property;

public class ArgumentFtl extends AbstractArgument {

    public ArgumentFtl(Property<?> property, String folder, boolean repeatedConflict, int min, int max) {
        super(property, folder, repeatedConflict, min, max);
    }

}
