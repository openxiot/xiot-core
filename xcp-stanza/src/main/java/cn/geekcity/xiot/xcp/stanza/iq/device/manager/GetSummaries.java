package cn.geekcity.xiot.xcp.stanza.iq.device.manager;

import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class GetSummaries {

    public static final String METHOD = "urn:xiot:get-summaries";

    private GetSummaries(){
    }

    public static final class Query extends IQQuery {
        public static final String DEVICES = "devices";
        private final List<String> devices;

        public Query(String id, List<String> devices) {
            super(id,  GetSummaries.METHOD);
            this.devices = devices;
        }

        public List<String> devices() {
            return devices;
        }

        public Result result(Map<String, Summary> summaries) {
            return new Result(this.id(), summaries);
        }
    }

    public static final class Result extends IQResult {
        public static final String DEVICES = "devices";
        private final Map<String, Summary> summaries;

        public Result(String id, Map<String, Summary> summaries) {
            super(id, GetSummaries.METHOD);
            this.summaries = summaries;
        }

        public Map<String, Summary> summaries() {
            return summaries;
        }
    }
}