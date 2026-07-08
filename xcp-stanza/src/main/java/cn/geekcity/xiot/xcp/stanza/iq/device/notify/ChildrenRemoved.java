package cn.geekcity.xiot.xcp.stanza.iq.device.notify;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.ArrayList;
import java.util.List;

public class ChildrenRemoved {

    public static final String METHOD = "urn:xiot:children-removed";

    private ChildrenRemoved() {
    }

    public static final class Query extends IQQuery {
        public static final String CHILDREN = "children";
        private final List<String> children = new ArrayList<>();

        public Query(String id, List<String> children) {
            super(id, ChildrenRemoved.METHOD);
            this.children.addAll(children);
        }

        public List<String> children() {
            return children;
        }

        public Result result() {
            return new Result(id());
        }
    }

    public static final class Result extends IQResult {
        public Result(String id) {
            super(id, ChildrenRemoved.METHOD);
        }
    }
}
