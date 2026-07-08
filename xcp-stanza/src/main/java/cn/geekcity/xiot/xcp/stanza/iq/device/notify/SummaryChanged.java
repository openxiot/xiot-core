package cn.geekcity.xiot.xcp.stanza.iq.device.notify;

import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

public class SummaryChanged {

    public static final String METHOD = "urn:xiot:summary-changed";

    private SummaryChanged() {
    }

    public static final class Query extends IQQuery {
        public static final String DID = "did";
        public static final String SUMMARY = "summary";
        private final String did;
        private final Summary summary;

        public Query(String id, String did, Summary summary) {
            super(id, SummaryChanged.METHOD);
            this.did = did;
            this.summary = summary;
        }

        public String did() {
            return did;
        }

        public Summary summary() {
            return summary;
        }

        public Result result() {
            return new Result(id());
        }
    }

    public static final class Result extends IQResult {
        public Result(String id) {
            super(id, SummaryChanged.METHOD);
        }
    }
}
