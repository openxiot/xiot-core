package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.urn.PropertyType;

/**
 * @author ouyang
 */
public class ElementDefinition {

    private PropertyType type;
    private int minSize = 8;
    private int maxSize = 255;

    public ElementDefinition(PropertyType type) {
        this.type = type;
    }

    public ElementDefinition(PropertyType type, int min, int max) {
        this.type = type;
        this.minSize = min;
        this.maxSize = max;
    }

    public PropertyType type() {
        return type;
    }

    public void type(PropertyType type) {
        this.type = type;
    }

    public int minSize() {
        return minSize;
    }

    public void minSize(int min) {
        this.minSize = min;
    }

    public int maxSize() {
        return maxSize;
    }

    public void maxSize(int max) {
        this.maxSize = max;
    }
}