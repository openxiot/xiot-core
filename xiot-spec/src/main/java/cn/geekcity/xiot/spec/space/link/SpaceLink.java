package cn.geekcity.xiot.spec.space.link;

import cn.geekcity.xiot.spec.space.Space;

import java.util.*;

public class SpaceLink extends Space {

    private SpaceLink child;

    public SpaceLink() {
    }

    public SpaceLink(String id) {
        super(id);
    }

    public SpaceLink(String id, String name) {
        super(id, name);
    }

    public SpaceLink(String id, String name, String rootId, String parentId, int index) {
        super(id, name, rootId, parentId, index);
    }

    public SpaceLink(Space space) {
        this(space.id(), space.name(), space.rootId(), space.parentId(), space.index());
    }

    public SpaceLink child() {
        return child;
    }

    public SpaceLink child(SpaceLink child) {
        this.child = child;
        return this;
    }

    public SpaceLink getSpaceLink(String spaceId) {
        if (spaceId == null || spaceId.isEmpty()) {
            return null;
        }

        if (spaceId.equals(this.id())) {
            return this;
        }

        return child.getSpaceLink(spaceId);
    }

//    public SpaceLink addDevices(List<SpaceDevice> devices) {
//        if (devices == null) {
//            return this;
//        }
//
//        Map<String, List<SpaceDevice>> map = new HashMap<>();
//
//        for (SpaceDevice device : devices) {
//            List<SpaceDevice> list = map.get(device.spaceId());
//            if (list == null) {
//                list = new ArrayList<>();
//                map.put(device.spaceId(), list);
//            }
//
//            list.add(device);
//        }
//
//        return addDevices(map);
//    }
//
//    public SpaceLink addRules(List<SpaceRule> rules) {
//        if (rules == null) {
//            return this;
//        }
//
//        Map<String, List<SpaceRule>> map = new HashMap<>();
//
//        for (SpaceRule rule : rules) {
//            List<SpaceRule> list = map.get(rule.spaceId());
//            if (list == null) {
//                list = new ArrayList<>();
//                map.put(rule.spaceId(), list);
//            }
//
//            list.add(rule);
//        }
//
//        return addRules(map);
//
//    }
//
//    public SpaceLink addUsers(List<SpaceUser> users) {
//        if (users == null) {
//            return this;
//        }
//
//        Map<String, List<SpaceUser>> map = new HashMap<>();
//
//        for (SpaceUser user : users) {
//            List<SpaceUser> list = map.get(user.spaceId());
//            if (list == null) {
//                list = new ArrayList<>();
//                map.put(user.spaceId(), list);
//            }
//
//            list.add(user);
//        }
//
//        return addUsers(map);
//    }
//
//    private SpaceLink addDevices(Map<String, List<SpaceDevice>> map) {
//        List<SpaceDevice> list = map.remove(this.id());
//        if (list != null) {
//            for (SpaceDevice device : list) {
//                this.devices().put(device.id(), device);
//            }
//        }
//
//        this.child.addDevices(map);
//
//        return this;
//    }
//
//
//    private SpaceLink addRules(Map<String, List<SpaceRule>> map) {
//        List<SpaceRule> list = map.remove(this.id());
//        if (list != null) {
//            for (SpaceRule rule : list) {
//                this.rules().put(rule.id(), rule);
//            }
//        }
//
//        child.addRules(map);
//
//        return this;
//    }
//
//
//    private SpaceLink addUsers(Map<String, List<SpaceUser>> map) {
//        List<SpaceUser> list = map.remove(this.id());
//        if (list != null) {
//            for (SpaceUser user : list) {
//                this.users().put(user.id(), user);
//            }
//        }
//
//        child.addUsers(map);
//
//        return this;
//    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(this.id());

        if (child != null) {
            sb.append(" -> ");
            sb.append(child);
        }

        return sb.toString();
    }

    public List<Space> toSpaces() {
        List<Space> spaces = new ArrayList<>();
        spaces.add(this);

        if (child != null) {
            spaces.addAll(child.toSpaces());
        }

        return spaces;
    }

    public static SpaceLink createLink(List<Space> list, String spaceId) {
        return createLink(list, spaceId, null);
    }

    public static SpaceLink createLink(List<Space> list, String spaceId, SpaceLinkDebugger debugger) {
        Map<String, SpaceLink> map = new HashMap<>();

        for (Space space : list) {
            map.put(space.id(), new SpaceLink(space));
        }

        if (debugger != null) {
            debugger.print("createLink spaces: " + map.size());
        }

        SpaceLink space = map.remove(spaceId);
        if (space == null) {
            if (debugger != null) {
                debugger.print("space not found: " + spaceId);
                for (Space x : list) {
                    debugger.print("space: " + x.id() + ", parent: " + x.parentId());
                }
            }
            return null;
        }

        SpaceLink link = build(space, map);
        if (debugger != null) {
            debugger.print("createLink: " + link);
        }

        return link;
    }

    // 从子空间一直往上构建，一直到根空间
    private static SpaceLink build(SpaceLink space, Map<String, SpaceLink> map) {
        if (space.parentId() == null) {
            return space;
        }

        SpaceLink parent = map.remove(space.parentId());
        if (parent != null) {
            parent.child(space);
            return build(parent, map);
        }

        return space;
    }

    public int depth() {
        if (child == null) {
            return 1;
        }

        return child.depth() + 1;
    }
}
