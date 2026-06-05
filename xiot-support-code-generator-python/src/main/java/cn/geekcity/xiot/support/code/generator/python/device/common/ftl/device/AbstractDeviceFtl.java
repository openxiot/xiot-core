package cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device;

import cn.geekcity.xiot.support.code.generator.python.device.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.code.generator.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Service;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class AbstractDeviceFtl extends SourceFtl {

    protected final DeviceInstance instance;


    public AbstractDeviceFtl(DeviceInstance instance, String relativePath, Supplier<String> parentPath) {
        super(parentPath);
        this.instance = instance;
        this.relativeFolders = getFolders(relativePath);
    }

    public String packageName() {
        List<String> folders = new ArrayList<>();
        folders.addAll(parentFolders);
        folders.addAll(relativeFolders);
        return String.join(".", folders);
    }

    public String fileName() {
        return SpecTypeUtils.getFileName(instance.type());
    }

    public String className() {
        return SpecTypeUtils.getClassName(instance.type());
    }

    public String deviceType() {
        return instance.type().toString();
    }

    protected abstract AbstractServiceFtl newServiceFtl(Service service, String folder, boolean repeatedConflict);

    public List<AbstractServiceFtl> services() {
        Set<Integer> repeatedList = new HashSet<>();
        Map<String, Integer> map = new HashMap<>();
        for (Service service : instance.services().values()) {
            if (map.containsKey(service.type().name())) {
                repeatedList.add(service.iid());
                repeatedList.add(map.get(service.type().name()));
            } else {
                map.put(service.type().name(), service.iid());
            }
        }
        return instance.services().values().stream()
                .map(x -> newServiceFtl(x, String.join("/", relativeFolders), repeatedList.contains(x.iid())))
                .collect(Collectors.toList());
    }

    public List<DescriptionFtl> descriptions() {
        return DescriptionFtl.from(instance.description());
    }

    public String comment() {
        String comment = instance.description().get("zh-CN");
        if (comment == null || comment.trim().isEmpty()) {
            comment = instance.description().get("en-US");
        }

        return comment;
    }
}
