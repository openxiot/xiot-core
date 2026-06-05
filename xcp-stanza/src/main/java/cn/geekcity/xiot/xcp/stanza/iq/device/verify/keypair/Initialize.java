package cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class Initialize {

    public static final String METHOD = "urn:xiot:initialize";

    private Initialize(){
    }

    public static final class Query extends IQQuery {
        public static final String VERSION = "version";
        public static final String AUTHENTICATION = "authentication";
        private final String version;
        private final String authentication;

        public Query(String id, String version, String authentication) {
            super(id, Initialize.METHOD);
            this.version = version;
            this.authentication = authentication;
        }

        public String version() {
            return version;
        }

        public String authentication() {
            return authentication;
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, Initialize.METHOD);
        }
    }
}
