package cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;

/**
 * @author ouyang
 */
public final class VerifyFinish {

    public static final String METHOD = "urn:xiot:verify-finish";

    private VerifyFinish(){
    }

    public static final class Query extends IQQuery {
        public static final String DEVICE_ID = "device-id";
        public static final String DEVICE_TYPE = "device-type";
        public static final String SIGNATURE = "signature";
        public static final String CODEC = "codec";
        public static final String PRIVATE = "_private";
        private final String deviceId;
        private final String deviceType;
        private final String signature;
        private final int codec;

        public Query(String id, String did, String type, String signature, int codec) {
            super(id, VerifyFinish.METHOD);
            this.deviceId = did;
            this.deviceType = type;
            this.signature = signature;
            this.codec = codec;
        }

        public String deviceId() {
            return deviceId;
        }

        public String deviceType() {
            return deviceType;
        }

        public String signature() {
            return signature;
        }

        public Result result() {
            return new Result(this.id());
        }

        public int codec() {
            return codec;
        }
    }

    public static final class Result extends IQResult {
        public Result(String id) {
            super(id, VerifyFinish.METHOD);
        }
    }
}