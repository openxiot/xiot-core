package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ValueListCodec {

    private ValueListCodec() {

    }

    public static <T> ValueList<T> decode(DataFormat format, JsonArray array) {
        List<ValueDefinition<T>> values = new ArrayList<>();

        for (Object o : array) {
            if (o instanceof JsonObject) {
                values.add(ValueListCodec.decode(format, (JsonObject)o));
            }
        }

        return new ValueList<>(values);
    }

    private static <T> ValueDefinition<T> decode(DataFormat format, JsonObject object) {
        return new ValueDefinition<>(format, object.getValue(Spec.VALUE), DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION)));
    }

    public static <T> JsonArray encode(ValueList<T> list) {
        return new JsonArray(list.values().stream().map(x -> new JsonObject()
                .put(Spec.VALUE, x.value().rawValue())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(x.description())))
                .collect(Collectors.toList()));
    }
}