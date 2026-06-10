package cn.geekcity.xiot.spec.codec.vertx.space.tree;

import cn.geekcity.xiot.spec.codec.vertx.space.SpaceCodec;
import cn.geekcity.xiot.spec.space.Space;
import cn.geekcity.xiot.spec.space.tree.SpaceTree;
import io.vertx.core.json.JsonArray;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Deprecated
public class SpaceTreeCodec {

    public static JsonArray encode(SpaceTree tree) {
        return SpaceCodec.encode(tree.toSpaces());
    }

    public static JsonArray encode(Collection<SpaceTree> trees) {
        List<Space> spaces = new ArrayList<>();

        for (SpaceTree tree : trees) {
            spaces.addAll(tree.toSpaces());
        }

        return SpaceCodec.encode(spaces);
    }

    public static SpaceTree decode(JsonArray array) {
        return SpaceTree.createTree(SpaceCodec.decode(array));
    }
}
