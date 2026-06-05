package cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device;

import cn.geekcity.xiot.spec.instance.Property;

import java.util.function.Supplier;

public abstract class AbstractArgument extends AbstractPropertyFtl {

    protected final int minRepeat;
    protected final int maxRepeat;

    public AbstractArgument(Property<?> property, String folder, Supplier<String> parentPath, boolean repeatedConflict, int min, int max) {
        super(property, folder, parentPath, repeatedConflict);
        this.minRepeat = min;
        this.maxRepeat = max;
    }

    public boolean optional() {
        return minRepeat == 0;
    }

    public boolean list() {
        return maxRepeat > 1;
    }

    public boolean hasMember() {
        return !members().isEmpty();
    }

    public int min() {
        return minRepeat;
    }

    public int max() {
        return maxRepeat;
    }

    public boolean formatString() {
        return super.pythonFormat().equals("String");
    }
}
