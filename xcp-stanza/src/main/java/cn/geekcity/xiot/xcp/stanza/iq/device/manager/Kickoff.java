package cn.geekcity.xiot.xcp.stanza.iq.device.manager;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
@Deprecated
public class Kickoff {

    public static final String METHOD = "urn:xiot:kickoff";

    private Kickoff() {
    }

    public static final class Query extends IQQuery {
        public static final String DID = "did";
        private String did;

        public Query(String id, String did) {
            this(id);
            this.did = did;
        }

        public Query(String id) {
            super(id, METHOD);
        }

        public String did() {
            return did;
        }

        public Kickoff.Result result() {
            return new Kickoff.Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, METHOD);
        }
    }
}
