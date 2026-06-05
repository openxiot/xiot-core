package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.EventID;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public final class EventOperationCodec {

    private EventOperationCodec() {
    }

    public static final Query QUERY = new Query();
    public static final Result RESULT = new Result();

    public static class Query extends AbstractOperationCodec<EventOperation, JsonObject> {

        @Override
        public EventOperation decode(Object o) {
            if (!(o instanceof JsonObject)) {
                return null;
            }

            JsonObject object = (JsonObject) o;
            EventID eid = EventID.parse(object.getString("eid", ""));

            EventOperation event = new EventOperation(eid);
            event.oid(object.getString("oid", ""));

            Object arguments = object.getValue("arguments", null);
            if (arguments != null) {
                if (arguments instanceof JsonArray) {
                    event.arguments(ArgumentOperationCodec.decode((JsonArray) arguments));
                } else if (arguments instanceof JsonObject) {
                    event.argumentsCompact(true);
                    event.arguments(ArgumentOperationCodec.decode((JsonObject) arguments));
                }
            }

            return event;
        }

        @Override
        public JsonObject encode(EventOperation event) {
            if (event.isError()) {
                return null;
            }

            JsonObject o = new JsonObject();
            o.put("eid", event.eid().toString());
            o.put("oid", event.oid());

            if (event.arguments().size() > 0) {
                o.put("arguments", ArgumentOperationCodec.encode(event.argumentsCompact(), event.arguments().values()));
            }

            return o;
        }
    }

    public static class Result extends AbstractOperationCodec<EventOperation, JsonObject> {

        @Override
        public EventOperation decode(Object o) {
            if (!(o instanceof JsonObject)) {
                return null;
            }

            JsonObject object = (JsonObject) o;

            int status = object.getInteger("status", Status.COMPLETED);
            String description = object.getString("description", "");

            EventID eid = EventID.parse(object.getString("eid", ""));

            EventOperation operation = new EventOperation(eid);
            operation.status(status);

            if (operation.isError()) {
                operation.description(description);
            }

            return operation;
        }

        @Override
        public JsonObject encode(EventOperation operation) {
            JsonObject object = new JsonObject();
            object.put("eid", operation.eid().toString());
            object.put("status", operation.status());
            if (!operation.isCompleted()) {
                object.put("description", operation.description());
            }

            return object;
        }
    }
}
