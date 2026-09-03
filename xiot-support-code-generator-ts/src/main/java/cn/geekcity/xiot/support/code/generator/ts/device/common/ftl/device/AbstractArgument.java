package cn.geekcity.xiot.support.code.generator.ts.device.common.ftl.device;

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
        return super.tsFormat().equals("string");
    }

    /**
     * 生成 ArgumentOperation.values 的 TypeScript 表达式：
     * 单值参数 -> [foo]; list 参数 -> foos; 组合参数 -> [foo.toMap()]; 组合 list 参数 -> foos.map(x => x.toMap())
     */
    public String argumentValue() {
        if (list()) {
            if (hasMember()) {
                return instanceName() + "s.map(x => x.toMap())";
            } else {
                return instanceName() + "s";
            }
        } else {
            if (hasMember()) {
                return "[" + instanceName() + ".toMap()]";
            } else {
                return "[" + instanceName() + "]";
            }
        }
    }
}
