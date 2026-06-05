package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSONArray;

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
            for (Object o : array) {
                T p = decode(o);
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
                    array.add(encode(p));
                }
            }
        }

        return array;
    }
}
