package cn.geekcity.xiot.spec.codec.fastjson.space.link;

import cn.geekcity.xiot.spec.codec.fastjson.space.SpaceCodec;
import cn.geekcity.xiot.spec.space.Space;
import cn.geekcity.xiot.spec.space.link.SpaceLink;
import com.alibaba.fastjson.JSONArray;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SpaceLinkCodec {

    public static JSONArray encode(SpaceLink link) {
        return SpaceCodec.encode(link.toSpaces());
    }

    public static JSONArray encode(Collection<SpaceLink> links) {
        List<Space> spaces = new ArrayList<>();

        for (SpaceLink link : links) {
            spaces.addAll(link.toSpaces());
        }

        return SpaceCodec.encode(spaces);
    }

    public static SpaceLink decode(JSONArray array, String spaceId) {
        return SpaceLink.createLink(SpaceCodec.decode(array), spaceId);
    }
}
