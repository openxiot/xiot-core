package cn.geekcity.xiot.support.code.generator.python.device.controlled.ftl;

import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device.AbstractArgument;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.function.Supplier;

public class ArgumentFtl extends AbstractArgument {

    public ArgumentFtl(
            Property<?> property,
            String relativePath,
            Supplier<String> parentPath,
            boolean repeatedConflict,
            int min,
            int max
    ) {
        super(property, relativePath, parentPath, repeatedConflict, min, max);
    }

}
