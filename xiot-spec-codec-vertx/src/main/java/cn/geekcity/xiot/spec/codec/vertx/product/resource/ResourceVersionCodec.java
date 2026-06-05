package cn.geekcity.xiot.spec.codec.vertx.product.resource;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.product.resource.ResourceVersion;
import cn.geekcity.xiot.spec.version.Version;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ResourceVersionCodec {

    private ResourceVersionCodec() {
    }

    public static List<ResourceVersion> decode(JsonArray array) {
        List<ResourceVersion> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ResourceVersion> resourceInstances) {
        return new JsonArray(resourceInstances.stream().map(ResourceVersionCodec::encode).collect(Collectors.toList()));
    }

    public static ResourceVersion decode(JsonObject o) {
        ResourceVersion v = new ResourceVersion()
                .version(Version.fromString(o.getString("version")))
                .md5(o.getString("md5"))
                .description(DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION)))
                .size(o.getInteger("size"))
                .url(o.getString("url"))
                .lifecycle(Lifecycle.fromString(o.getString("lifecycle")))
                .createBy(o.getString("createBy"))
                .updateBy(o.getString("updateBy"))
                ;

        long createAt = o.getLong("createAt", 0L);
        long updateAt = o.getLong("updateAt", 0L);

        if (createAt > 0) {
            v.createAt(createAt);
        }

        if (updateAt > 0) {
            v.updateAt(updateAt);
        }

        return v;
    }

    public static JsonObject encode(ResourceVersion x) {
        JsonObject o = new JsonObject()
                .put("version", x.version().toString())
                .put("md5", x.md5())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()))
                .put("size", x.size())
                .put("url", x.url())
                .put("lifecycle", x.lifecycle().toString())
                .put("createBy", x.createBy())
                .put("updateBy", x.updateBy())
                ;

        if (x.createAt() != null) {
            o.put("createAt", x.createAtTime());
        }

        if (x.updateAt() != null) {
            o.put("updateAt", x.updateAtTime());
        }

        return o;
    }
}
