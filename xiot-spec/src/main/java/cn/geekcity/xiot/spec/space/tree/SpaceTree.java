package cn.geekcity.xiot.spec.space.tree;

import cn.geekcity.xiot.spec.space.Space;

import java.util.*;

public class SpaceTree extends Space {

    private final List<SpaceTree> children = new ArrayList<>();
    private boolean parentFound = false;

    public SpaceTree() {
    }

    public SpaceTree(String id) {
        super(id);
    }

    public SpaceTree(String id, String name) {
        super(id, name);
    }

    public SpaceTree(String id, String name, String rootId, String parentId, int index) {
        super(id, name, rootId, parentId, index);
    }

    public SpaceTree(Space space) {
        this(space.id(), space.name(), space.rootId(), space.parentId(), space.index());
    }

    public List<SpaceTree> children() {
        return children;
    }

    public boolean hasSpaceTree(String spaceId) {
        SpaceTree tree = getSpaceTree(spaceId);
        return tree != null;
    }

    public SpaceTree getSpaceTree(String spaceId) {
        if (spaceId == null || spaceId.isEmpty()) {
            return null;
        }

        if (spaceId.equals(this.id())) {
            return this;
        }

        for (SpaceTree child : children) {
            SpaceTree spaceTree = child.getSpaceTree(spaceId);
            if (spaceTree != null) {
                return spaceTree;
            }
        }

        return null;
    }

//    public SpaceTree addDevices(List<SpaceDevice> devices) {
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
//    public SpaceTree addRules(List<SpaceRule> rules) {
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
//    public SpaceTree addUsers(List<SpaceUser> users) {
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
//    private SpaceTree addDevices(Map<String, List<SpaceDevice>> devices) {
//        List<SpaceDevice> list = devices.remove(this.id());
//        if (list != null) {
//            for (SpaceDevice device : list) {
//                this.devices().put(device.id(), device);
//            }
//        }
//
//        for (SpaceTree child : this.children) {
//            child.addDevices(devices);
//        }
//
//        return this;
//    }
//
//
//    private SpaceTree addRules(Map<String, List<SpaceRule>> map) {
//        List<SpaceRule> list = map.remove(this.id());
//        if (list != null) {
//            for (SpaceRule rule : list) {
//                this.rules().put(rule.id(), rule);
//            }
//        }
//
//        for (SpaceTree child : this.children) {
//            child.addRules(map);
//        }
//
//        return this;
//    }
//
//
//    private SpaceTree addUsers(Map<String, List<SpaceUser>> map) {
//        List<SpaceUser> list = map.remove(this.id());
//        if (list != null) {
//            for (SpaceUser user : list) {
//                this.users().put(user.id(), user);
//            }
//        }
//
//        for (SpaceTree child : this.children) {
//            child.addUsers(map);
//        }
//
//        return this;
//    }

    public List<Space> toSpaces() {
        List<Space> spaces = new ArrayList<>();
        spaces.add(this);

        for (SpaceTree child : this.children) {
            spaces.addAll(child.toSpaces());
        }

        return spaces;
    }

    public static Map<String, SpaceTree> createTrees(Map<String, List<Space>> spaces) {
        Map<String, SpaceTree> trees = new HashMap<>();

        for (Map.Entry<String, List<Space>> x : spaces.entrySet()) {
            SpaceTree tree = createTree(x.getValue());
            if (tree != null) {
                trees.put(x.getKey(), tree);
            }
        }

        return trees;
    }

    public static SpaceTree createTree(List<Space> list) {
        List<SpaceTree> trees = createTrees(list);
        if (trees.size() == 1) {
            return trees.get(0);
        }

        return null;
    }

    public static List<SpaceTree> createTrees(List<Space> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        } else {
            List<SpaceTree> nodes = new ArrayList<>();

            for (Space space : list) {
                nodes.add(new SpaceTree(space));
            }

            return buildTrees(nodes);
        }
    }

    private static List<SpaceTree> buildTrees(List<SpaceTree> nodes) {
        int size = nodes.size();

        // check !!!

        for (int i = 0; i < size; ++i) {
            for (int j = i + 1; j < size; ++j) {
                SpaceTree a = nodes.get(i);
                SpaceTree b = nodes.get(j);

                if (a.id().equals(b.id())) {
                    continue;
                }

                // A is B's parent
                if (a.id().equals(b.parentId())) {
                    b.parentFound = true;
                    a.children().add(b);
                    continue;
                }

                // B is A's parent
                if (b.id().equals(a.parentId())) {
                    a.parentFound = true;
                    b.children().add(a);
                }
            }
        }

//        return nodes.stream().filter(x -> !x.parentFound).collect(Collectors.toList());

        List<SpaceTree> result = new ArrayList<>();

        for (SpaceTree node : nodes) {
            if (! node.parentFound) {
                result.add(node);
            }
        }

        return result;
    }
}
