package cn.geekcity.xiot.spec.codec.vertx.space.link;

import cn.geekcity.xiot.spec.codec.vertx.space.SpaceCodec;
import cn.geekcity.xiot.spec.space.Space;
import cn.geekcity.xiot.spec.space.link.SpaceLink;
import io.vertx.core.json.JsonArray;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Deprecated
public class SpaceLinkCodec {

    public static JsonArray encode(SpaceLink link) {
        return SpaceCodec.encode(link.toSpaces());
    }

    public static JsonArray encode(Collection<SpaceLink> links) {
        List<Space> spaces = new ArrayList<>();

        for (SpaceLink link : links) {
            spaces.addAll(link.toSpaces());
        }

        return SpaceCodec.encode(spaces);
    }

    public static SpaceLink decode(JsonArray array, String spaceId) {
        return SpaceLink.createLink(SpaceCodec.decode(array), spaceId);
    }
}
