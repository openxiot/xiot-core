package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.definition.property.Access;
import io.vertx.core.json.JsonArray;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class AccessCodec {

    private AccessCodec() {

    }

    public static Access decode(JsonArray array) {
        List<String> accessList = array.stream()
                .filter(x -> x instanceof String)
                .map(x -> (String) x)
                .collect(Collectors.toList());
        return Access.valueOf(accessList);
    }
}