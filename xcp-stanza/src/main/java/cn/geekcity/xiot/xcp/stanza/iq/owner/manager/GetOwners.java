package cn.geekcity.xiot.xcp.stanza.iq.owner.manager;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.List;

public final class GetOwners {

    public static final String METHOD = "urn:xiot:get-owners";

    private GetOwners() {
    }

    public static final class Query extends IQQuery {
        public Query(String id) {
            super(id, GetOwners.METHOD);
        }

        public Result result(List<DeviceOwner> owners) {
            return new Result(this.id(), owners);
        }
    }

    public static final class Result extends IQResult {
        public static final String OWNERS = "owners";
        private final List<DeviceOwner> owners;

        public Result(String id, List<DeviceOwner> owners) {
            super(id, GetOwners.METHOD);
            this.owners = owners;
        }

        public List<DeviceOwner> owners() {
            return owners;
        }
    }
}