package cn.geekcity.xiot.xcp.stanza.iq.owner.manager;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

public final class RemoveOwner {

    public static final String METHOD = "urn:xiot:remove-owner";

    private RemoveOwner() {
    }

    public static final class Query extends IQQuery {
        public static final String OWNER = "owner";
        private final DeviceOwner owner;

        public Query(String id, DeviceOwner ownerId) {
            super(id, RemoveOwner.METHOD);
            this.owner = ownerId;
        }

        public DeviceOwner owner() {
            return owner;
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, RemoveOwner.METHOD);
        }
    }
}