package cn.geekcity.xiot.spec.codec.generic.product.resource;


import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.product.resource.ResourceVersion;
import cn.geekcity.xiot.spec.version.Version;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ResourceVersionCodec {

    private ResourceVersionCodec() {
    }

    public static List<ResourceVersion> decode(JSONArray array) {
        List<ResourceVersion> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ResourceVersion> resourceInstances) {
        List<JSONObject> list = new ArrayList<>();

        for (ResourceVersion resourceInstance : resourceInstances) {
            list.add(ResourceVersionCodec.encode(resourceInstance));
        }

        return new JSONArray(list);
    }

    public static ResourceVersion decode(JSONObject o) {
        ResourceVersion v = new ResourceVersion()
                .md5(o.getString("md5"))
                .description(DescriptionCodec.decode(o.get(Spec.DESCRIPTION)))
                .lifecycle(Lifecycle.fromString(o.getString("lifecycle")))
                .url(o.getString("url")).version(Version.fromString(o.getString("version")))
                .createBy(o.getString("createBy"))
                .updateBy(o.getString("updateBy"))
                ;

        long createAt = o.optLong("createAt", 0L);
        long updateAt = o.optLong("updateAt", 0L);

        if (createAt > 0) {
            v.createAt(createAt);
        }

        if (updateAt > 0) {
            v.updateAt(updateAt);
        }

        return v;
    }

    public static JSONObject encode(ResourceVersion x) {
        JSONObject o = new JSONObject()
                .put("md5", x.md5())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()))
                .put("size", x.size())
                .put("createBy", x.createBy())
                .put("updateBy", x.updateBy())
                .put("url", x.url())
                .put("lifecycle", x.lifecycle().toString())
                .put("version", x.version().toString());

        if (x.createAt() != null) {
            o.put("createAt", x.createAtTime());
        }

        if (x.updateAt() != null) {
            o.put("updateAt", x.updateAtTime());
        }

        return o;
    }
}
