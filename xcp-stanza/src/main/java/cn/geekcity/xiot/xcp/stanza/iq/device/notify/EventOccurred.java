package cn.geekcity.xiot.xcp.stanza.iq.device.notify;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

public class EventOccurred {

    public static final String METHOD = "urn:xiot:event-occurred";

    private EventOccurred() {
    }

    public static final class Query extends IQQuery {
        private final EventOperation event;

        public Query(String id, EventOperation event) {
            super(id, EventOccurred.METHOD);
            this.event = event;
        }

        public EventOperation event() {
            return event;
        }

        public Result result() {
            return new Result(id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, EventOccurred.METHOD);
        }
    }
}
