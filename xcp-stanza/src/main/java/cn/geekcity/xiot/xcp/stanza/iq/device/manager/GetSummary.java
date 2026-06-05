package cn.geekcity.xiot.xcp.stanza.iq.device.manager;

import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class GetSummary {

    public static final String METHOD = "urn:xiot:get-summary";

    private GetSummary() {
    }

    public static final class Query extends IQQuery {
        public static final String DID = "did";
        private final String did;

        public Query(String id, String did) {
            super(id, GetSummary.METHOD);
            this.did = did;
        }

        public String did() {
            return did;
        }

        public Result result(Summary summary) {
            return new Result(this.id(), summary);
        }
    }

    public static final class Result extends IQResult {
        public static final String SUMMARY = "summary";
        private final Summary summary;

        public Result(String id, Summary summary) {
            super(id, GetSummary.METHOD);
            this.summary = summary;
        }

        public Summary summary() {
            return summary;
        }
    }
}