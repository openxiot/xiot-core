package cn.geekcity.xiot.xcp.stanza.iq.owner;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
@Deprecated
public final class TakeOwnership {

    public static final String METHOD = "urn:xiot:take-ownership";

    private TakeOwnership() {
    }

    public static final class Query extends IQQuery {
        public static final String DATA = "data";
        private final String data;

        public Query(String id, String data) {
            super(id, TakeOwnership.METHOD);
            this.data = data;
        }

        public String data() {
            return this.data;
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, TakeOwnership.METHOD);
        }
    }
}