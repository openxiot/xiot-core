package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.constant.Spec;
import cn.geekcity.zcl.spec.definition.attribute.BitDefinition;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class BitDefinitionCodec {

    public static BitDefinition decode(JsonObject o) {
        int bit = o.getInteger(Spec.BIT, 0);
        String description = o.getString(Spec.DESCRIPTION, "");
        String value0 = o.getString(Spec.BIT_VALUE_0, "");
        String value1 = o.getString(Spec.BIT_VALUE_1, "");
        return new BitDefinition(bit, description, value0, value1);
    }

    public static JsonObject encode(BitDefinition def) {
        return new JsonObject()
                .put(Spec.BIT, def.bit())
                .put(Spec.DESCRIPTION, def.description())
                .put(Spec.BIT_VALUE_0, def.value0())
                .put(Spec.BIT_VALUE_1, def.value1());
    }

    public static List<BitDefinition> decode(JsonArray array) {
        List<BitDefinition> bits = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    bits.add(BitDefinitionCodec.decode((JsonObject) o));
                }
            }
        }

        return bits;
    }

    public static JsonArray encode(List<BitDefinition> list) {
        return new JsonArray(list.stream().map(BitDefinitionCodec::encode).collect(Collectors.toList()));
    }
}
