package cn.geekcity.xiot.support.code.generator.python.device.common.ftl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DescriptionFtl  {

    private final String name;
    private final String value;

    public static List<DescriptionFtl> from(Map<String, String> description) {
        List<DescriptionFtl> list = new ArrayList<>();

        for (Map.Entry<String, String> e : description.entrySet()) {
            list.add(new DescriptionFtl(e.getKey(), e.getValue()));
        }

        return list;
    }

    public DescriptionFtl(String name, String value) {
        this.name = name;
        this.value = value;
    }

    public String name() {
        return name;
    }

    public String value() {
        return value;
    }
}
