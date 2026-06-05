package cn.geekcity.xiot.spec.codec.generic.operation;

import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.ActionID;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class ActionOperationCodec {

    private ActionOperationCodec() {
    }

    public static final Query QUERY = new Query();
    public static final Result RESULT = new Result();

    public static class Query extends AbstractOperationCodec<ActionOperation, JSONObject> {

        @Override
        public ActionOperation decode(Object object) {
            if (!(object instanceof JSONObject)) {
                return null;
            }

            JSONObject o = (JSONObject) object;
            ActionID aid = ActionID.parse(o.optString("aid", ""));
            String oid = o.optString("oid", "");

            ActionOperation action = new ActionOperation(aid);
            action.oid(oid);

            Object in = o.opt("in");
            if (in != null) {
                if (in instanceof JSONArray) {
                    action.in(ArgumentOperationCodec.decode((JSONArray) in));
                } else if (in instanceof JSONObject) {
                    action.argumentsCompact(true);
                    action.in(ArgumentOperationCodec.decode((JSONObject) in));
                }
            }

            return action;
        }

        @Override
        public JSONObject encode(ActionOperation action) {
            if (action.isError()) {
                return null;
            }

            JSONObject o = new JSONObject();
            o.put("aid", action.aid().toString());

            if (action.oid() != null) {
                if (action.oid().length() > 0) {
                    o.put("oid", action.oid());
                }
            }

            if (action.in().size() > 0) {
                o.put("in", ArgumentOperationCodec.encode(action.argumentsCompact(), action.in().values()));
            }

            return o;
        }
    }

    public static class Result extends AbstractOperationCodec<ActionOperation, JSONObject> {

        @Override
        public ActionOperation decode(Object object) {
            if (!(object instanceof JSONObject)) {
                return null;
            }

            JSONObject o = (JSONObject) object;

            ActionID aid = ActionID.parse(o.optString("aid", ""));
            String oid = o.optString("oid", "");
            int status = o.optInt("status", Status.COMPLETED);
            String description = o.optString("description", "");
            Object out = o.opt("out");

            ActionOperation action = new ActionOperation(aid);
            action.status(status);
            action.oid(oid);

            if (action.isCompleted()) {
                if (out != null) {
                    if (out instanceof JSONArray) {
                        action.out(ArgumentOperationCodec.decode((JSONArray) out));
                    } else if (out instanceof JSONObject) {
                        action.argumentsCompact(true);
                        action.out(ArgumentOperationCodec.decode((JSONObject) out));
                    }
                }
            } else {
                action.status(status);
                action.description(description);
            }

            return action;
        }

        @Override
        public JSONObject encode(ActionOperation action) {
            JSONObject o = new JSONObject();
            o.put("aid", action.aid().toString());
            o.put("status", action.status());

            if (action.oid() != null) {
                if (action.oid().length() > 0) {
                    o.put("oid", action.oid());
                }
            }

            if (action.isCompleted()) {
                if (action.out().size() > 0) {
                    o.put("out", ArgumentOperationCodec.encode(action.argumentsCompact(), action.out().values()));
                }
            } else {
                o.put("description", action.description());
            }

            return o;
        }
    }
}
