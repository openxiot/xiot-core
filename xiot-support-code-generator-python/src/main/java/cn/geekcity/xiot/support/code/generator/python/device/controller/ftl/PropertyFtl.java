package cn.geekcity.xiot.support.code.generator.python.device.controller.ftl;

import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractPropertyFtl;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.function.Supplier;

public class PropertyFtl extends AbstractPropertyFtl {

    public PropertyFtl(
            Property<?> property,
            String relativePath,
            Supplier<String> parentPath,
            boolean repeatedConflict
    ) {
        super(property, relativePath, parentPath, repeatedConflict);
    }

}
