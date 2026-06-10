package cn.geekcity.xiot.spec.codec.generic.space.tree;

import cn.geekcity.xiot.spec.codec.generic.space.SpaceCodec;
import cn.geekcity.xiot.spec.space.Space;
import cn.geekcity.xiot.spec.space.tree.SpaceTree;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Deprecated
public class SpaceTreeCodec {

    public static JSONArray encode(SpaceTree tree) {
        return SpaceCodec.encode(tree.toSpaces());
    }

    public static JSONArray encode(Collection<SpaceTree> trees) {
        List<Space> spaces = new ArrayList<>();

        for (SpaceTree tree : trees) {
            spaces.addAll(tree.toSpaces());
        }

        return SpaceCodec.encode(spaces);
    }

    public static SpaceTree decode(JSONArray array) {
        return SpaceTree.createTree(SpaceCodec.decode(array));
    }
}
