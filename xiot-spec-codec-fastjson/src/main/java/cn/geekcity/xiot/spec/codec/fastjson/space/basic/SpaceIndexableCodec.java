package cn.geekcity.xiot.spec.codec.fastjson.space.basic;

import cn.geekcity.xiot.spec.codec.fastjson.operation.AbstractOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.space.basic.SpaceIndexable;
import com.alibaba.fastjson.JSONObject;


public class SpaceIndexableCodec {

    private SpaceIndexableCodec() {
    }

    public static final Query QUERY = new Query();
    public static final Result RESULT = new Result();

    public static class Query extends AbstractOperationCodec<SpaceIndexable, JSONObject> {

        @Override
        public SpaceIndexable decode(Object x) {
            if (!(x instanceof JSONObject)) {
                return null;
            }

            JSONObject o = (JSONObject) x;
            String id = FastJsonUtil.getStringWithDefault(o, "id", "");
            int index = FastJsonUtil.getIntWithDefault(o, "index", 0);
            return new SpaceIndexable(id, index);
        }

        @Override
        public JSONObject encode(SpaceIndexable x) {
            return  new JSONObject()
                    .fluentPut("id", x.id())
                    .fluentPut("index", x.index());
        }
    }

    public static class Result extends AbstractOperationCodec<SpaceIndexable, JSONObject> {

        @Override
        public SpaceIndexable decode(Object x) {
            if (!(x instanceof JSONObject)) {
                return null;
            }

            JSONObject o = (JSONObject) x;
            String id = FastJsonUtil.getStringWithDefault(o, "id", "");
            int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
            String description = FastJsonUtil.getStringWithDefault(o, "description", null);
            return new SpaceIndexable(id, status, description);
        }

        @Override
        public JSONObject encode(SpaceIndexable x) {
            JSONObject o = new JSONObject().fluentPut("id", x.id()).fluentPut("status", x.status());
            if (x.description() != null) {
                o.put("description", x.description());
            }

            return o;
        }
    }
}
