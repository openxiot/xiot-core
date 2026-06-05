package cn.geekcity.xiot.spec.image;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.*;

/**
 * @author ouyang
 */
public class DeviceImage extends DeviceInstance {

    private String did;
    private Summary summary;
    private final Map<String, DeviceImage> children = new HashMap<>();
    private boolean parentFound = false;

    public DeviceImage(Urn type) {
        super(type);
    }

    public DeviceImage(Urn type, Map<String, String> description, List<ServiceImage> services) {
        super(type, description, null);
        for (Service service : services) {
            this.services().put(service.iid(), service);
        }
    }

    @Override
    public String toString() {
        return did;
    }

    public String did() {
        return this.did;
    }

    public Summary summary() {
        return summary;
    }

    public DeviceImage did(String did) {
        this.did = did;
        return this;
    }

    public DeviceImage summary(Summary summary) {
        this.summary = summary;
        return this;
    }

    public List<PropertyOperation> getLastPropertyOperations() {
        List<PropertyOperation> properties = new ArrayList<>();
        for (Service s : services().values()) {
            for (Property<?> p : s.properties().values()) {
                if (p instanceof PropertyImage) {
                    PropertyImage<?> x = (PropertyImage<?>)p;
                    if (x.readable()) {
                        if (x.lastOperation() != null) {
                            properties.add(x.lastOperation());
                        }
                    }
                }
            }
        }

        return properties;
    }

//    public PropertyOperation createPropertyOperation(String name) {
//        for (Service service : services().values()) {
//            for (Property<DataValue<?>> property : service.properties().values()) {
//                if (property.type().name().equals(name)) {
//                    return new PropertyOperation(new PropertyID(did, service.iid(), property.iid()));
//                }
//            }
//        }
//
//        return null;
//    }

//    @Deprecated
//    public List<Property> getChangedProperties() {
//        List<Property> list = new ArrayList<>();
//
//        for (Service s : this.services().values()) {
//            for (Property p : s.properties().values()) {
//                if (p.notifiable() && p.isChanged()) {
//                    list.add(p);
//                    p.cleanState();
//                }
//            }
//        }
//
//        return list;
//    }

    public List<PropertyID> getReadablePropertyIDs() {
        List<PropertyID> properties = new ArrayList<>();

        for (Map.Entry<Integer, Service> e : services().entrySet()) {
            int siid = e.getKey();
            Service s = e.getValue();

            for (Map.Entry<Integer, Property<?>> ee : s.properties().entrySet()) {
                int piid = ee.getKey();
                Property<?> p = ee.getValue();
                if (p.readable()) {
                    properties.add(new PropertyID(did, siid, piid));
                }
            }
        }

        return properties;
    }

    /**
     * update device online status
     *
     * @param online the device online status
     */
    public void online(boolean online) {
        this.summary().online(online);

        for (DeviceImage child : children.values()) {
            child.online(online);
        }
    }

    /**
     * received query for GetProperties, try read values valueOf device
     *
     * @param list the properties in the query for get
     */
    public void tryRead(Collection<PropertyOperation> list) {
        for (PropertyOperation o : list) {
            tryRead(o);
        }
    }

    public void tryRead(PropertyOperation o) {
        DeviceImage device = getNode(o.pid().did());
        if (device != null) {
            ServiceImage service = (ServiceImage) device.services().get(o.pid().siid());
            if (service != null) {
                service.tryRead(o);
            } else {
                o.status(Status.SERVICE_NOT_FOUND);
                o.description("service not found");
            }
        } else {
            o.status(Status.DEVICE_ID_NOT_EXIST);
            o.description("device not found, root: " + did);
        }
    }

//    public void checkPropertyValues(Collection<PropertyOperation> list) {
//        for (PropertyOperation o : list) {
//            checkPropertyValue(o);
//        }
//    }

    public void checkPropertyValue(PropertyOperation o) {
        DeviceImage device = getNode(o.pid().did());
        if (device != null) {
            ServiceImage service = (ServiceImage) device.services().get(o.pid().siid());
            if (service != null) {
                service.checkPropertyValue(o);
            } else {
                o.status(Status.SERVICE_NOT_FOUND);
                o.description("service not found");
            }
        } else {
            o.status(Status.DEVICE_ID_NOT_EXIST);
            o.description("device not found, root: " + did);
        }
    }

    /**
     * received query for SetProperties, try write values to device
     *
     * @param list the properties in the query for set
     * @param save save the values of properties to device if true
     */
    public void tryWrite(Collection<PropertyOperation> list, boolean save) {
        for (PropertyOperation o : list) {
            tryWrite(o, save);
        }
    }

    public void tryWrite(PropertyOperation o, boolean save) {
        DeviceImage device = getNode(o.pid().did());
        if (device != null) {
            ServiceImage service = (ServiceImage) device.services().get(o.pid().siid());
            if (service != null) {
                service.tryWrite(o, save);
            } else {
                o.status(Status.SERVICE_NOT_FOUND);
                o.description("service not found");
            }
        } else {
            o.status(Status.DEVICE_ID_NOT_EXIST);
            o.description("device not found, root: " + did);
        }
    }

    /**
     * received query for Action, try invoke the action
     *
     * @param list the action in the query for invocation
     */
    public void tryInvoke(Collection<ActionOperation> list) {
        for (ActionOperation o : list) {
            tryInvoke(o);
        }
    }

    public void tryInvoke(ActionOperation o) {
        DeviceImage device = getNode(o.aid().did());
        if (device != null) {
            ServiceImage service = (ServiceImage) device.services().get(o.aid().siid());
            if (service != null) {
                service.tryInvoke(o);
            } else {
                o.status(Status.SERVICE_NOT_FOUND);
                o.description("service not found");
            }
        } else {
            o.status(Status.DEVICE_ID_NOT_EXIST);
            o.description("device not found, root: " + did);
        }
    }

    public void tryEventOccurred(EventOperation o) {
        DeviceImage device = getNode(o.eid().did());
        if (device != null) {
            ServiceImage service = (ServiceImage) device.services().get(o.eid().siid());
            if (service != null) {
                service.tryEventOccurred(o);
            } else {
                o.status(Status.SERVICE_NOT_FOUND);
                o.description("service not found");
            }
        } else {
            o.status(Status.DEVICE_ID_NOT_EXIST);
            o.description("device not found, root: " + did);
        }
    }

    /**
     * received result for get properties
     *
     * @param list the properties in the result for get
     */
    public void onGetProperties(Collection<PropertyOperation> list) {
        for (PropertyOperation o : list) {
            ServiceImage s = (ServiceImage) this.services().get(o.pid().siid());
            if (s != null) {
                s.update(o);
            } else {
                o.status(Status.SERVICE_NOT_FOUND);
                o.description("service not found");
            }
        }
    }

    /**
     * received query for PropertiesChanged
     *
     * @param list the properties in the query for properties changed
     */
    public void onPropertiesChanged(List<PropertyOperation> list) {
        for (PropertyOperation o : list) {
            this.onPropertyChanged(o);
        }
    }

    private void onPropertyChanged(PropertyOperation o) {
        DeviceImage device = getNode(o.pid().did());
        if (device != null) {
            ServiceImage service = (ServiceImage) device.services().get(o.pid().siid());
            if (service != null) {
                service.onPropertyChanged(o);
            } else {
                o.status(Status.SERVICE_NOT_FOUND);
                o.description("service not found");
            }
        } else {
            o.status(Status.DEVICE_ID_NOT_EXIST);
            o.description("device not found, root: " + did);
        }
    }

    /**
     * return children of this device
     *
     * @return children devices
     */
    public Map<String, DeviceImage> children() {
        return children;
    }

    /**
     * add children
     *
     * @param nodes all nodes
     * @return all node trees
     */
    public List<DeviceImage> add(List<DeviceImage> nodes) {
        List<DeviceImage> result = new ArrayList<>();

        try {
            checkNode(nodes);

            List<DeviceImage> trees = createTrees(nodes);
            for (DeviceImage tree : trees) {
                if (did.equals(tree.summary.parentId())) {
                    tree.parentFound = true;
                    children.put(tree.did, tree);
                }
            }

            for (DeviceImage tree : trees) {
                if (tree.parentFound) {
                    result.addAll(tree.getAll());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    private void checkNode(List<DeviceImage> nodes) {
        Map<String, DeviceImage> nodeMap = new HashMap<>();
        for (DeviceImage node : nodes) {
            nodeMap.put(node.did, node);
        }

        if (nodes.size() != nodeMap.size()) {
            throw new RuntimeException("invalid tree: did appeared more than once");
        }

        for (DeviceImage node : nodes) {
            DeviceImage temp = node;
            Map<String, DeviceImage> path = new HashMap<>();
            while (true) {

                if (temp == null) {
                    break;
                }

                if (this.did.equals(temp.summary.parentId())) {
                    break;
                }

                if (path.containsKey(temp.did)) {
                    throw new RuntimeException("invalid tree: tree looped");
                }

                path.put(temp.did, temp);
                temp = nodeMap.get(temp.summary.parentId());
            }
        }
    }

    private List<DeviceImage> getAll() {
        List<DeviceImage> list = new ArrayList<>();

        list.add(this);

        for (DeviceImage value : children.values()) {
            list.addAll(value.getAll());
        }

        return list;
    }

    private List<DeviceImage> createTrees(List<DeviceImage> nodes) {
        int size = nodes.size();

        // check !!!

        for (int i = 0; i < size; ++i) {
            for (int j = i + 1; j < size; ++j) {
                DeviceImage a = nodes.get(i);
                DeviceImage b = nodes.get(j);

                if (a.did.equals(b.did)) {
                    continue;
                }

                // A is B's parent
                if (a.did.equals(b.summary.parentId())) {
                    b.parentFound = true;
                    a.children.put(b.did, b);
                    continue;
                }

                // B is A's parent
                if (b.did.equals(a.summary.parentId())) {
                    a.parentFound = true;
                    b.children.put(a.did, a);
                }
            }
        }

//        return nodes.stream().filter(x -> !x.parentFound).collect(Collectors.toList());

        List<DeviceImage> result = new ArrayList<>();

        for (DeviceImage node : nodes) {
            if (! node.parentFound) {
                result.add(node);
            }
        }

        return result;
    }

    public boolean add(DeviceImage node) {
        DeviceImage parent = getParent(node);
        if (parent != null) {
            parent.children.put(node.did, node);
            return true;
        }

        return false;
    }

    public DeviceImage remove(String nodeId) {
        if (this.children.containsKey(nodeId)) {
            return this.children.remove(nodeId);
        }

        for (DeviceImage child : children.values()) {
            DeviceImage device = child.remove(nodeId);
            if (device != null) {
                return device;
            }
        }

        return null;
    }

    public DeviceImage getNode(String did) {
        if (did == null) {
            return null;
        }

        if (did.equals(this.did)) {
            return this;
        }

        DeviceImage child = children.get(did);
        if (child != null) {
            return child;
        }

        for (DeviceImage device : children.values()) {
            DeviceImage node = device.getNode(did);
            if (node != null) {
                return node;
            }
        }

        return null;
    }

    private DeviceImage getParent(DeviceImage node) {
        if (node.did.isEmpty()) {
            return null;
        }

        if (node.summary.parentId() == null) {
            return null;
        }

        if (node.summary.parentId().isEmpty()) {
            return null;
        }

        if (node.did().equals(node.summary.parentId())) {
            return null;
        }

        return getNode(node.summary.parentId());
    }

    public List<Shadow> getShadow(String did) {
        List<Shadow> list = new ArrayList<>();

        DeviceImage node = getNode(did);
        if (node != null) {
            for (Service s : node.services().values()) {
                for (Property<?> p : s.properties().values()) {
                    if (p instanceof PropertyImage<?>) {
                        if (p.readable()) {
                            list.add(new Shadow(did, s.iid(), p.iid(), p.getValue()));
                        }
                    }
                }
            }
        }

        return list;
    }
}