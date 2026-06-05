package cn.geekcity.xiot.spec.codec.generic.operation;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public abstract class AbstractOperationCodec<T, K> {

    public List<T> decode(JSONArray array) {
        List<T> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                T p = decode(array.get(i));
                if (p != null) {
                    list.add(p);
                }
            }
        }

        return list;
    }

    public abstract T decode(Object o);

    public abstract K encode(T p);

    public JSONArray encode(Collection<T> list) {
        JSONArray array = new JSONArray();

        if (list != null) {
            if (list.size() > 0) {
                for (T p : list) {
                    array.put(encode(p));
                }
            }
        }

        return array;
    }
}
