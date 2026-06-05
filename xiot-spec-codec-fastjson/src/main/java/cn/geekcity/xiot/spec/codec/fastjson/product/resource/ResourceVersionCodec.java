package cn.geekcity.xiot.spec.codec.fastjson.product.resource;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.product.resource.ResourceVersion;
import cn.geekcity.xiot.spec.version.Version;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
        return new JSONArray(resourceInstances.stream().map(ResourceVersionCodec::encode).collect(Collectors.toList()));
    }

    public static ResourceVersion decode(JSONObject o) {
        return new ResourceVersion()
                .createAt(o.getString("createAt"))
                .md5(o.getString("md5"))
                .description(DescriptionCodec.decode(o.get(Spec.DESCRIPTION)))
                .size(o.getInteger("size"))
                .url(o.getString("url"))
                .lifecycle(Lifecycle.fromString(o.getString("lifecycle")))
                .version(Version.fromString(o.getString("version")))
                .createBy(o.getString("createBy"));
    }

    public static JSONObject encode(ResourceVersion x) {
        return new JSONObject()
                .fluentPut("createAt", x.createAt())
                .fluentPut("md5", x.md5())
                .fluentPut(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()))
                .fluentPut("size", x.size())
                .fluentPut("url", x.url())
                .fluentPut("lifecycle", x.lifecycle().toString())
                .fluentPut("createBy", x.createBy())
                .fluentPut("version", x.version().toString());
    }
}
