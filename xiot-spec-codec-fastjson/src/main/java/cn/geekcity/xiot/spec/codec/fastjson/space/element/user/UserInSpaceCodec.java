package cn.geekcity.xiot.spec.codec.fastjson.space.element.user;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.space.element.user.UserInSpace;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class UserInSpaceCodec {

    public static UserInSpace decode(JSONObject o) {
        String id = FastJsonUtil.getStringWithDefault(o, "id", "");
        String role = FastJsonUtil.getStringWithDefault(o, "role", "");
        long notBefore = FastJsonUtil.getLongWithDefault(o, "notBefore", 0L);
        long notAfter = FastJsonUtil.getLongWithDefault(o, "notAfter", 0L);
        int index = FastJsonUtil.getIntWithDefault(o, "index", 0);
        return new UserInSpace(id, role, notBefore, notAfter, index);
    }

    public static JSONObject encode(UserInSpace x) {
        return  new JSONObject()
                .fluentPut("id", x.id())
                .fluentPut("role", x.role())
                .fluentPut("notBefore", x.notBefore())
                .fluentPut("notAfter", x.notAfter())
                .fluentPut("index", x.index())
                ;
    }
    
    public static JSONArray encode(Collection<UserInSpace> collection) {
        JSONArray array = new JSONArray();

        if (collection != null) {
            List<UserInSpace> list = new ArrayList<>(collection);
            list.sort(new Comparator<UserInSpace>() {
                @Override
                public int compare(UserInSpace a, UserInSpace b) {
                    return a.index() - b.index();
                }
            });

            for (UserInSpace x : list) {
                array.add(encode(x));
            }
        }

        return array;
    }

    public static List<UserInSpace> decode(JSONArray array) {
        List<UserInSpace> users = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                users.add(decode(array.getJSONObject(i)));
            }
        }

        return users;
    }
}
