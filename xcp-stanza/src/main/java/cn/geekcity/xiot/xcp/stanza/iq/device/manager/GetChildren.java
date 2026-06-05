package cn.geekcity.xiot.xcp.stanza.iq.device.manager;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class GetChildren {

    public static final String METHOD = "urn:xiot:get-children";

    private GetChildren(){
    }

    public static final class Query extends IQQuery {
        public static final String DID = "did";
        private String did;

        public Query(String id, String did) {
            super(id,  GetChildren.METHOD);
            this.did = did;
        }

        public String did() {
            return did;
        }

        public Query did(String did) {
            this.did = did;
            return this;
        }

        public Result result(List<Device> children) {
            return new Result(this.id(), children);
        }
    }

    public static final class Result extends IQResult {
        public static final String CHILDREN = "children";
        private List<Device> children = new ArrayList<>();

        public Result(String id, List<Device> children) {
            super(id, GetChildren.METHOD);

            if (children != null) {
                this.children = children;
            }
        }

        public List<Device> children() {
            return children;
        }
    }
}