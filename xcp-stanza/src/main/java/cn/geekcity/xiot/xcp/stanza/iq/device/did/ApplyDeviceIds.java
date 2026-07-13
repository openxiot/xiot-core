package cn.geekcity.xiot.xcp.stanza.iq.device.did;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.List;
import java.util.Map;

public final class ApplyDeviceIds {

    public static final String METHOD = "urn:xiot:apply-device-ids";

    private ApplyDeviceIds() {
    }

    public static final class Query extends IQQuery {

        public static final String ORG_ID = "orgId";
        public static final String SIGNATURE = "signature";
        public static final String DEVICE_FINGERPRINTS = "deviceFingerprints";

        private final String orgId;
        private final String signature;
        private final List<String> deviceFingerprints;

        public Query(String id, String orgId, String signature, List<String> deviceFingerprints) {
            super(id, ApplyDeviceIds.METHOD);
            this.orgId = orgId;
            this.signature = signature;
            this.deviceFingerprints = deviceFingerprints;
        }

        public String orgId() {
            return orgId;
        }

        public String signature() {
            return signature;
        }

        public List<String> deviceFingerprints() {
            return deviceFingerprints;
        }

        public Result result(Map<String, String> devices) {
            return new Result(this.id(), devices);
        }
    }

    public static final class Result extends IQResult {
        public static final String DEVICES = "devices";
        private final Map<String, String> devices;

        public Result(String id, Map<String, String> devices) {
            super(id, ApplyDeviceIds.METHOD);
            this.devices = devices;
        }

        public Map<String, String> devices() {
            return devices;
        }
    }
}