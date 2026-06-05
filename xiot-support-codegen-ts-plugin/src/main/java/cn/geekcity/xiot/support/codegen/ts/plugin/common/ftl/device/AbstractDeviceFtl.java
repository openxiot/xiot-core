package cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Service;

import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractDeviceFtl {
    protected final DeviceInstance instance;
    protected List<String> jsFolders;

    public AbstractDeviceFtl(DeviceInstance instance, String path) {
        this.instance = instance;

        String[] list = path.split("/");
        if (list.length > 1) {
            String str = list[list.length - 1].replace("-", "");
            jsFolders = Arrays.stream(str.split("/")).collect(Collectors.toList());
        } else {
            for (int i = 0; i < list.length; i++) {
                System.out.format("path[%d]: %s\n", i, list[i]);
            }
        }
    }

    public String packageName() {
        return String.join("/", jsFolders);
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
//                .map(x -> newServiceFtl(x, String.join("/", jsFolders), repeatedList.contains(x.iid())))
                .map(x -> newServiceFtl(x, "", repeatedList.contains(x.iid())))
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
