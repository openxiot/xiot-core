package cn.geekcity.xiot.spec.codec.generic.operation;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.EventID;
import org.json.JSONArray;
import org.json.JSONObject;

public final class EventOperationCodec {

    private EventOperationCodec() {
    }

    public static final Query QUERY = new Query();
    public static final Result RESULT = new Result();

    public static class Query extends AbstractOperationCodec<EventOperation, JSONObject> {

        @Override
        public EventOperation decode(Object object) {
            if (!(object instanceof JSONObject)) {
                return null;
            }

            JSONObject o = (JSONObject) object;

            EventID eid = EventID.parse(o.optString("eid", ""));
            EventOperation operation = new EventOperation(eid);
            operation.oid(o.optString("oid", ""));

            Object args = o.opt("arguments");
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
            if (!(object instanceof JSONObject)) {
                return null;
            }

            JSONObject o = (JSONObject) object;

            EventID aid = EventID.parse(o.optString("eid", ""));
            int status = o.optInt("status", Status.COMPLETED);
            String description = o.optString("description", "");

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
