package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.urn.PropertyType;

/**
 * @author ouyang
 */
public class ArgumentDefinition {

    private PropertyType type;
    private int minRepeat = 1;
    private int maxRepeat = 1;

    public ArgumentDefinition(PropertyType type) {
        this.type = type;
    }

    public ArgumentDefinition(PropertyType type, int min, int max) {
        this.type = type;
        this.minRepeat = min;
        this.maxRepeat = max;
    }

    public PropertyType type() {
        return type;
    }

    public void type(PropertyType type) {
        this.type = type;
    }

    public int minRepeat() {
        return minRepeat;
    }

    public void minRepeat(int min) {
        this.minRepeat = min;
    }

    public int maxRepeat() {
        return maxRepeat;
    }

    public void maxRepeat(int max) {
        this.maxRepeat = max;
    }
}