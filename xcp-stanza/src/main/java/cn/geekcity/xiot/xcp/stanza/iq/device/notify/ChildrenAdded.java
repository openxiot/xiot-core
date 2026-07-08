package cn.geekcity.xiot.xcp.stanza.iq.device.notify;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.ArrayList;
import java.util.List;

public class ChildrenAdded {

    public static final String METHOD = "urn:xiot:children-added";

    private ChildrenAdded() {
    }

    public static final class Query extends IQQuery {
        public static final String CHILDREN = "children";
        private final List<Device> children = new ArrayList<>();

        public Query(String id, List<Device> children) {
            super(id, ChildrenAdded.METHOD);
            this.children.addAll(children);
        }

        public List<Device> children() {
            return children;
        }

        public Result result() {
            return new Result(id());
        }
    }

    public static final class Result extends IQResult {
        public Result(String id) {
            super(id, ChildrenAdded.METHOD);
        }
    }
}
