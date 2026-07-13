package cn.geekcity.xiot.xcp.stanza.iq.device.did;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

public final class ApplyDeviceId {

    public static final String METHOD = "urn:xiot:apply-device-id";

    private ApplyDeviceId() {
    }

    public static final class Query extends IQQuery {

        public static final String ORG_ID = "orgId";
        public static final String SIGNATURE = "signature";
        public static final String DEVICE_FINGERPRINT = "deviceFingerprint";

        private final String orgId;
        private final String signature;
        private final String deviceFingerprint;

        public Query(String id, String orgId, String signature, String deviceFingerprint) {
            super(id, ApplyDeviceId.METHOD);
            this.orgId = orgId;
            this.signature = signature;
            this.deviceFingerprint = deviceFingerprint;
        }

        public String orgId() {
            return orgId;
        }

        public String signature() {
            return signature;
        }

        public String deviceFingerprint() {
            return deviceFingerprint;
        }

        public Result result(String did) {
            return new Result(this.id(), did);
        }
    }

    public static final class Result extends IQResult {
        public static final String DID = "did";
        private final String did;

        public Result(String id, String did) {
            super(id, ApplyDeviceId.METHOD);
            this.did = did;
        }

        public String did() {
            return did;
        }
    }
}