package cn.geekcity.xiot.xcp.stanza.iq.device.manager;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
@Deprecated
public final class RemoveChild {

    public static final String METHOD = "urn:xiot:remove-child";

    private RemoveChild(){
    }

    public static final class Query extends IQQuery {
        public static final String DID = "did";
        public static final String CHILD = "child";
        private final String did;
        private final String childId;

        public Query(String id, String did, String childId) {
            super(id,  RemoveChild.METHOD);
            this.did = did;
            this.childId = childId;
        }

        public String did() {
            return did;
        }

        public String childId() {
            return childId;
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, RemoveChild.METHOD);
        }
    }
}