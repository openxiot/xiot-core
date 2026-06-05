package cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class VerifyStart {

    public static final String METHOD = "urn:xiot:verify-start";

    private VerifyStart(){
    }

    public static final class Query extends IQQuery {
        public static final String PUBLIC_KEY = "public-key";
        private final String publicKey;

        public Query(String id, String publicKey) {
            super(id, VerifyStart.METHOD);
            this.publicKey = publicKey;
        }

        public String publicKey() {
            return publicKey;
        }

        public Result result(String publicKey, String signature) {
            return new Result(this.id(), publicKey, signature);
        }
    }

    public static final class Result extends IQResult {
        public static final String PUBLIC_KEY = "public-key";
        public static final String SIGNATURE = "signature";
        private final String publicKey;
        private final String signature;

        public Result(String id, String publicKey, String signature) {
            super(id, VerifyStart.METHOD);
            this.publicKey = publicKey;
            this.signature = signature;
        }

        public String publicKey() {
            return publicKey;
        }

        public String signature() {
            return signature;
        }
    }
}