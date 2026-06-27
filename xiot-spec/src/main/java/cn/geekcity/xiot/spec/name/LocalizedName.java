package cn.geekcity.xiot.spec.name;

import java.util.HashMap;
import java.util.Map;

public class LocalizedName {

    private Map<String, String> value = new HashMap<>();

    public LocalizedName() {
    }

    public LocalizedName(Map<String, String> value) {
        this.value = value;
    }

    public Map<String, String> value() {
        return value;
    }

    public void value(Map<String, String> value) {
        this.value = value;
    }
}
