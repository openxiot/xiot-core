package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.definition.attribute.ValueList;
import cn.geekcity.zcl.spec.definition.attribute.data.DataFormat;
import io.vertx.core.json.JsonArray;

import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ValueListCodec {

    private ValueListCodec() {
    }

    public static ValueList decode(DataFormat format, JsonArray array) {
        return new ValueList(array.stream().map(x -> ValueDefinitionCodec.decode(format, x)).collect(Collectors.toList()));
    }

    public static JsonArray encode(ValueList list) {
        return new JsonArray(list.values().stream().map(ValueDefinitionCodec::encode).collect(Collectors.toList()));
    }
}