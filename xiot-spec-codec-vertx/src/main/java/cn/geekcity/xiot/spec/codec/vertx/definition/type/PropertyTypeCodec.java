package cn.geekcity.xiot.spec.codec.vertx.definition.type;

import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import io.vertx.core.json.JsonArray;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class PropertyTypeCodec {

    private PropertyTypeCodec() {

    }

    public static List<PropertyType> decode(JsonArray array) {
        if (array == null) {
            return null;
        }
        return array.stream()
                .filter(x -> x instanceof String)
                .map(x -> PropertyType.parse((String)x))
                .collect(Collectors.toList());
    }

    public static JsonArray encode(List<PropertyType> list) {
        return new JsonArray(list.stream().map(Urn::toString).collect(Collectors.toList()));
    }
}