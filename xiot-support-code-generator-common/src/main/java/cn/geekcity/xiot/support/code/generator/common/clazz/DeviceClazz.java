package cn.geekcity.xiot.support.code.generator.common.clazz;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.support.code.generator.common.utils.SpecTypeUtils;

public class DeviceClazz {

    private final String organization;
    private final String type;
    private final String model;
    private final String name;
    private final String fileName;
    private final String folder;

    public DeviceClazz(Urn type) {
        this.organization = type.organization().replace("-", "");
        this.type = "_" + type.name().replace("-", "").replace("_", "");
        this.model = "_" + type.model().replace("-", "").replace("_", "");
        this.name = SpecTypeUtils.getClassName(type);
        this.fileName = SpecTypeUtils.getFileName(type);
        this.folder = this.organization + "/" + this.type + "/" + this.model;
    }

    public String organization() {
        return organization;
    }

    public String type() {
        return type;
    }

    public String model() {
        return model;
    }

    public String name() {
        return name;
    }

    public String fileName() {
        return fileName;
    }

    public String folder() {
        return folder;
    }
}
