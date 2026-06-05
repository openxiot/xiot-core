package cn.geekcity.xiot.xcp.stanza.iq.owner.notify;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

public class OwnershipDisclaimed {

    public static final String METHOD = "urn:xiot:ownership-disclaimed";

    private OwnershipDisclaimed() {
    }

    public static final class Query extends IQQuery {
        public static final String OWNER = "owner";
        private final DeviceOwner owner;

        public Query(String id, DeviceOwner owner) {
            super(id, OwnershipDisclaimed.METHOD);
            this.owner = owner;
        }

        public DeviceOwner owner() {
            return owner;
        }

        public Result result() {
            return new Result(id());
        }
    }

    public static final class Result extends IQResult {
        public Result(String id) {
            super(id, OwnershipDisclaimed.METHOD);
        }
    }
}
