package cn.geekcity.zcl.spec.definition.attribute;

public class BitDefinition {

    private int bit;
    private String description;
    private String value0;
    private String value1;

    public BitDefinition(int bit, String description, String value0, String value1) {
        this.bit = bit;
        this.description = description;
        this.value0 = value0;
        this.value1 = value1;
    }

    public int bit() {
        return bit;
    }

    public BitDefinition bit(int bit) {
        this.bit = bit;
        return this;
    }

    public String description() {
        return description;
    }

    public BitDefinition description(String description) {
        this.description = description;
        return this;
    }

    public String value0() {
        return value0;
    }

    public BitDefinition value0(String value0) {
        this.value0 = value0;
        return this;
    }

    public String value1() {
        return value1;
    }

    public BitDefinition value1(String value1) {
        this.value1 = value1;
        return this;
    }
}
