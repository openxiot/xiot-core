package cn.geekcity.xiot.xcp.stanza.iq.device.manager;

import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

public final class GetShadow {

    public static final String METHOD = "urn:xiot:get-shadow";

    private GetShadow(){
    }

    public static final class Query extends IQQuery {
        public static final String DID = "did";
        private String did;

        public Query(String id, String did) {
            super(id,  GetShadow.METHOD);
            this.did = did;
        }

        public String did() {
            return did;
        }

        public Query did(String did) {
            this.did = did;
            return this;
        }

        public Result result(DeviceShadow device) {
            return new Result(this.id(), device);
        }
    }

    public static final class Result extends IQResult {
        public static final String DEVICE = "device";
        private final DeviceShadow device;

        public Result(String id, DeviceShadow device) {
            super(id, GetShadow.METHOD);
            this.device = device;
        }

        public DeviceShadow device() {
            return device;
        }
    }
}