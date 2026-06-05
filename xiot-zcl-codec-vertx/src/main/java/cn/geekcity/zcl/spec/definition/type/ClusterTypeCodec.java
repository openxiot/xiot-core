package cn.geekcity.zcl.spec.definition.type;

import io.vertx.core.json.JsonArray;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ClusterTypeCodec {

    private ClusterTypeCodec() {

    }

    public static List<ClusterType> decode(JsonArray array) {
        if (array == null) {
            return null;
        }
        return array.stream()
                .filter(x -> x instanceof String)
                .map(x -> ClusterType.parse((String)x))
                .collect(Collectors.toList());
    }

    public static JsonArray encode(List<ClusterType> list) {
        return new JsonArray(list.stream().map(Urn::toString).collect(Collectors.toList()));
    }
}