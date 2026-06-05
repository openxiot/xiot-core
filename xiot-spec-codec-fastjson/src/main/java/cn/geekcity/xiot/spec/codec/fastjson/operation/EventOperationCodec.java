package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.EventID;

import java.util.Map;

public final class EventOperationCodec {

    private EventOperationCodec() {
    }

    public static final Query QUERY = new Query();
    public static final Result RESULT = new Result();

    public static class Query extends AbstractOperationCodec<EventOperation, JSONObject> {

        @Override
        public EventOperation decode(Object object) {
            JSONObject o;
            if (object instanceof JSONObject) {
                o = (JSONObject) object;
            } else if (object instanceof Map) {
                o = (JSONObject) JSONObject.toJSON(object);
            } else {
                return null;
            }

            EventID eid = EventID.parse(FastJsonUtil.getStringWithDefault(o, "eid", ""));
            EventOperation operation = new EventOperation(eid);
            operation.oid(FastJsonUtil.getStringWithDefault(o, "oid", ""));

            Object args = o.get("arguments");
            if (args != null) {
                if (args instanceof JSONArray) {
                    operation.arguments(ArgumentOperationCodec.decode((JSONArray) args));
                } else if (args instanceof JSONObject) {
                    operation.argumentsCompact(true);
                    operation.arguments(ArgumentOperationCodec.decode((JSONObject) args));
                }
            }

            return operation;
        }

        @Override
        public JSONObject encode(EventOperation operation) {
            if (operation.isError()) {
                return null;
            }

            JSONObject o = new JSONObject();
            o.put("eid", operation.eid().toString());
            o.put("oid", operation.oid());

            if (operation.arguments().size() > 0) {
                o.put("arguments", ArgumentOperationCodec.encode(operation.argumentsCompact(), operation.arguments().values()));
            }

            return o;
        }
    }

    public static class Result extends AbstractOperationCodec<EventOperation, JSONObject> {

        @Override
        public EventOperation decode(Object object) {
            JSONObject o;
            if (object instanceof JSONObject) {
                o = (JSONObject) object;
            } else if (object instanceof Map) {
                o = (JSONObject) JSONObject.toJSON(object);
            } else {
                return null;
            }

            EventID aid = EventID.parse(FastJsonUtil.getStringWithDefault(o, "eid", ""));
            int status = FastJsonUtil.getIntWithDefault(o, "status", Status.COMPLETED);
            String description = FastJsonUtil.getStringWithDefault(o, "description", "");

            EventOperation operation = new EventOperation(aid);
            operation.status(status);

            if (operation.isError()) {
                operation.description(description);
            }

            return operation;
        }

        @Override
        public JSONObject encode(EventOperation operation) {
            JSONObject object = new JSONObject();
            object.put("eid", operation.eid().toString());
            object.put("status", operation.status());

            if (! operation.isCompleted()) {
                object.put("description", operation.description());
            }

            return object;
        }
    }
}
