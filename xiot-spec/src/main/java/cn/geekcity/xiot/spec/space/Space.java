package cn.geekcity.xiot.spec.space;

public class Space {

    private String id;
    private String name;
    private String rootId;
    private String parentId;
    private int index;

    public Space() {
    }

    public Space(Space other) {
        this(other.id, other.name, other.rootId, other.parentId, other.index);
    }

    public Space(String id) {
        this(id, "", null, null, 0);
    }

    public Space(String id, String name) {
        this(id, name, null, null, 0);
    }

    public Space(String id, String name, String rootId, String parentId, int index) {
        this.id = id;
        this.name = name;
        this.rootId = rootId;
        this.parentId = parentId;
        this.index = index;

        // 如果parentId为空，则一定是个根节点；
        if (this.parentId == null) {
            this.rootId = id;
        }
    }

//    public Space(String id, String name, String rootId, String parentId, int index, Collection<DeviceInSpace> devices, Collection<RuleInSpace> rules, Collection<UserInSpace> users) {
//        this(id, name, rootId, parentId, index);
//
//        for (DeviceInSpace device : devices) {
//            this.devices.put(device.id(), device);
//        }
//
//        for (RuleInSpace rule : rules) {
//            this.rules.put(rule.id(), rule);
//        }
//
//        for (UserInSpace user : users) {
//            this.users.put(user.id(), user);
//        }
//    }

    public boolean isRoot() {
        if (rootId != null) {
            return rootId.equals(id);
        }

        return parentId == null;
    }

    public boolean isNotRoot() {
        return !isRoot();
    }

    public boolean isChildNodeOf(String root) {
        if (this.isRoot()) {
            return false;
        }

        if (root == null) {
            return false;
        }

        return root.equals(this.rootId);
    }

    public String id() {
        return id;
    }

    public Space id(String id) {
        this.id = id;
        return this;
    }


    public String name() {
        return name;
    }

    public Space name(String name) {
        this.name = name;
        return this;
    }

    public String rootId() {
        return rootId;
    }

    public Space rootId(String rootId) {
        this.rootId = rootId;
        return this;
    }

    public String parentId() {
        return parentId;
    }

    public Space parentId(String parentId) {
        this.parentId = parentId;
        return this;
    }

    public boolean parentChanged(String newParentId) {
        if (this.parentId == null) {
            return newParentId != null;
        } else {
            return ! this.parentId.equals(newParentId);
        }
    }

    public int index() {
        return index;
    }

    public Space index(int index) {
        this.index = index;
        return this;
    }

//    public Map<String, DeviceInSpace> devices() {
//        return devices;
//    }
//
//    public Space devices(Collection<DeviceInSpace> devices) {
//        for (DeviceInSpace device : devices) {
//            this.devices.put(device.id(), device);
//        }
//        return this;
//    }
//
//    public Map<String, RuleInSpace> rules() {
//        return rules;
//    }
//
//    public Space rules(Collection<RuleInSpace> rules) {
//        for (RuleInSpace rule : rules) {
//            this.rules.put(rule.id(), rule);
//        }
//        return this;
//    }
//
//    public Map<String, UserInSpace> users() {
//        return users;
//    }
//
//    public Space users(Collection<UserInSpace> users) {
//        for (UserInSpace user : users) {
//            this.users.put(user.id(), user);
//        }
//        return this;
//    }
//
//
//    public ArrayList<UserInSpace> usersInSpace() {
//        return new ArrayList<>(users.values());
//    }
//
//    public ArrayList<DeviceInSpace> devicesInSpace() {
//        return new ArrayList<>(devices.values());
//    }
//
//    public ArrayList<RuleInSpace> rulesInSpace() {
//        return new ArrayList<>(rules.values());
//    }
}
