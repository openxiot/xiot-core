package cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.instance.Property;

public abstract class AbstractArgument extends AbstractPropertyFtl {

    protected final int minRepeat;
    protected final int maxRepeat;

    public AbstractArgument(Property<?> property, String folder, boolean repeatedConflict, int min, int max) {
        super(property, folder, repeatedConflict);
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

    public String argumentImport() {
        if (property.format() == DataFormat.COMBINATION) {
            return String.format("%s, %sValue", className(), className());
        } else {
            return className();
        }
    }

    public boolean formatString() {
        return super.tsFormat().equals("String");
//        return super.tsFormat().equals("string");
    }
}
