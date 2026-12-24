package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap8;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap16;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap32;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmask8;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmask16;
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
        Object value = object.getValue(Spec.VALUE);
        if (value == null && object.containsKey(Spec.BIT)) {
            value = object.getValue(Spec.BIT);
        }
        return new ValueDefinition<>(format, value, DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION)));
    }

    public static <T> JsonArray encode(ValueList<T> list) {
        return new JsonArray(list.values().stream().map(x -> {
            JsonObject o = new JsonObject();
            if (isBitmap(x.value())) {
                o.put(Spec.BIT, x.value().rawValue());
            } else {
                o.put(Spec.VALUE, x.value().rawValue());
            }
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()));
            return o;
        }).collect(Collectors.toList()));
    }

    private static boolean isBitmap(DataValue<?> value) {
        return value instanceof Vbitmap8 || value instanceof Vbitmap16 || value instanceof Vbitmap32
                || value instanceof Vbitmask8 || value instanceof Vbitmask16;
    }
}