package cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.device;

import cn.geekcity.xiot.support.codegen.ts.plugin.common.ftl.DescriptionFtl;
import cn.geekcity.xiot.support.codegen.ts.plugin.common.utils.SpecTypeUtils;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public abstract class AbstractServiceFtl {

    protected final Service service;
    protected final String folderName;
    protected final List<String> serviceFolders;
    protected final List<String> propertiesFolders;
    protected final boolean repeatedConflict;

    public AbstractServiceFtl(Service service, String folder, boolean repeatedConflict) {
        this.repeatedConflict = repeatedConflict;
        this.service = service;
        this.folderName = "_" + this.getTypeName().replace("-", "");
        this.serviceFolders = Arrays.stream(folder.replaceAll("-", "").split("/")).collect(Collectors.toList());
        this.serviceFolders.add(folderName);
        this.propertiesFolders = Arrays.stream(folder.replaceAll("-", "").split("/")).collect(Collectors.toList());
        this.propertiesFolders.add(folderName);
        this.propertiesFolders.add("properties");
    }

    public Service service() {
        return service;
    }

    public String folderName() {
        return folderName;
    }

    public String packageName() {
        return String.join("", serviceFolders);
    }

    public String propertiesPackageName() {
        return String.join("/", propertiesFolders);
    }

    protected String getTypeName() {
        return this.repeatedConflict ? service.type().name() + service.iid() : service.type().name();
    }

    public String className() {
        AtomicInteger version = new AtomicInteger(service.type().version());

        service.properties().values().forEach(x -> {
            if (x.type().version() > version.get()) {
                version.set(x.type().version());
            }
        });

        service.actions().values().forEach(x -> {
            if (x.type().version() > version.get()) {
                version.set(x.type().version());
            }
        });

        service.events().values().forEach(x -> {
            if (x.type().version() > version.get()) {
                version.set(x.type().version());
            }
        });

        return SpecTypeUtils.getClassName(this.getTypeName(), version.get());
    }

    public String instanceName() {
        return SpecTypeUtils.getInstanceName(this.getTypeName());
    }

    public String serviceType() {
        return service.type().toString();
    }

    public int iid() {
        return service.iid();
    }

    protected abstract AbstractPropertyFtl newPropertyFtl(Property<?> property, String folder, boolean repeatedConflict);

    public List<AbstractPropertyFtl> properties() {
        Set<Integer> repeatedList = new HashSet<>();
        Map<String, Integer> map = new HashMap<>();
        for (Property<?> property : service.properties().values()) {
            if (map.containsKey(property.type().name())) {
                repeatedList.add(property.iid());
                repeatedList.add(map.get(property.type().name()));
            } else {
                map.put(property.type().name(), property.iid());
            }
        }
        return service.properties().values().stream().map(x -> newPropertyFtl(x, "", repeatedList.contains(x.iid()))).collect(Collectors.toList());
    }

    protected abstract AbstractActionFtl newActionFtl(Action action, List<AbstractPropertyFtl> properties, String folder, boolean repeatedConflict);

    public List<AbstractActionFtl> actions() {
        Set<Integer> repeatedList = new HashSet<>();
        Map<String, Integer> map = new HashMap<>();
        for (Action action : service.actions().values()) {
            if (map.containsKey(action.type().name())) {
                repeatedList.add(action.iid());
                repeatedList.add(map.get(action.type().name()));
            } else {
                map.put(action.type().name(), action.iid());
            }
        }
        return service.actions().values().stream().map(x ->
                newActionFtl(x, properties(), "", repeatedList.contains(x.iid()))).collect(Collectors.toList());
    }

    protected abstract AbstractEventFtl newEventFtl(Event event, List<AbstractPropertyFtl> properties, String folder, boolean repeatedConflict);

    public List<AbstractEventFtl> events() {
        Set<Integer> repeatedList = new HashSet<>();
        Map<String, Integer> map = new HashMap<>();
        for (Event event : service.events().values()) {
            if (map.containsKey(event.type().name())) {
                repeatedList.add(event.iid());
                repeatedList.add(map.get(event.type().name()));
            } else {
                map.put(event.type().name(), event.iid());
            }
        }
        return service.events().values().stream().map(x ->
                newEventFtl(x, properties(), "", repeatedList.contains(x.iid()))).collect(Collectors.toList());
    }

    public List<DescriptionFtl> descriptions() {
        return DescriptionFtl.from(service.description());
    }

    public String comment() {
        String comment = service.description().get("zh-CN");
        if (comment == null || comment.trim().isEmpty()) {
            comment = service.description().get("en-US");
        }

        return comment;
    }
}
