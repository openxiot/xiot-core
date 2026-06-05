package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.ActionID;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public final class ActionOperationCodec {

    private ActionOperationCodec() {
    }

    public static final Query QUERY = new Query();
    public static final Result RESULT = new Result();

    public static class Query extends AbstractOperationCodec<ActionOperation, JsonObject> {

        @Override
        public ActionOperation decode(Object o) {
            if (!(o instanceof JsonObject)) {
                return null;
            }

            JsonObject object = (JsonObject) o;
            ActionID aid = ActionID.parse(object.getString("aid", ""));
            String oid = object.getString("oid", "");

            ActionOperation operation = new ActionOperation(aid);
            operation.oid(oid);

            Object in = object.getValue("in", null);
            if (in != null) {
                if (in instanceof JsonArray) {
                    operation.in(ArgumentOperationCodec.decode((JsonArray) in));
                } else if (in instanceof JsonObject) {
                    operation.argumentsCompact(true);
                    operation.in(ArgumentOperationCodec.decode((JsonObject) in));
                }
            }

            return operation;
        }

        @Override
        public JsonObject encode(ActionOperation action) {
            if (action.isError()) {
                return null;
            }

            JsonObject o = new JsonObject();
            o.put("aid", action.aid().toString());

            if (action.oid() != null) {
                if (!action.oid().isEmpty()) {
                    o.put("oid", action.oid());
                }
            }

            if (!action.in().isEmpty()) {
                o.put("in", ArgumentOperationCodec.encode(action.argumentsCompact(), action.in().values()));
            }

            return o;
        }
    }

    public static class Result extends AbstractOperationCodec<ActionOperation, JsonObject> {

        @Override
        public ActionOperation decode(Object o) {
            if (!(o instanceof JsonObject)) {
                return null;
            }

            JsonObject object = (JsonObject) o;

            int status = object.getInteger("status", Status.COMPLETED);
            String description = object.getString("description", "");
            ActionID aid = ActionID.parse(object.getString("aid", ""));
            String oid = object.getString("oid", "");
            Object out = object.getValue("out", null);

            ActionOperation action = new ActionOperation(aid);
            action.status(status);
            action.oid(oid);

            if (action.isCompleted()) {
                if (out != null) {
                    if (out instanceof JsonArray) {
                        action.out(ArgumentOperationCodec.decode((JsonArray) out));
                    } else if (out instanceof JsonObject) {
                        action.argumentsCompact(true);
                        action.out(ArgumentOperationCodec.decode((JsonObject) out));
                    }
                }
            } else {
                action.status(status);
                action.description(description);
            }

            return action;
        }

        @Override
        public JsonObject encode(ActionOperation action) {
            JsonObject o = new JsonObject();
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
