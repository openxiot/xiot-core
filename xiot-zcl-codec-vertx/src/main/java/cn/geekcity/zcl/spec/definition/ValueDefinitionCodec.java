package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.constant.Spec;
import cn.geekcity.zcl.spec.definition.attribute.ValueDefinition;
import cn.geekcity.zcl.spec.definition.attribute.data.DataFormat;
import io.vertx.core.json.JsonObject;

public final class ValueDefinitionCodec {

    public static ValueDefinition decode(DataFormat format, Object object) {
        if (object instanceof JsonObject) {
            JsonObject o = (JsonObject) object;
            return new ValueDefinition(format, o.getValue(Spec.VALUE), DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION)));
        }

        return new ValueDefinition(format, object, null);
    }

    public static Object encode(ValueDefinition def) {
        if (def.description() != null) {
            return new JsonObject().put(Spec.VALUE, def.value().getObjectValue()).put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        }

        return def.value().getObjectValue();
    }
}
