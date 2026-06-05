package cn.geekcity.xiot.spec.codec.vertx.operation;

import io.vertx.core.json.JsonArray;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public abstract class AbstractOperationCodec<T, K> {

    public List<T> decode(JsonArray array) {
        if (array == null) {
            return new ArrayList<>();
        }

        return array.stream()
                .map(this::decode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public abstract T decode(Object o);

    public abstract K encode(T p);

    public JsonArray encode(Collection<T> list) {
        if (list == null) {
            return new JsonArray();
        }

        List<Object> array = list.stream()
                .map(this::encode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return new JsonArray(array);
    }
}
