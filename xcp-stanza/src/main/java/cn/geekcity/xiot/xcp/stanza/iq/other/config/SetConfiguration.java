package cn.geekcity.xiot.xcp.stanza.iq.other.config;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
@Deprecated
public final class SetConfiguration {

    public static final String METHOD = "urn:xiot:set-config";

    private SetConfiguration(){
    }

    public static final class Query extends IQQuery {
        public static final String CONFIG = "config";
        private final String config;

        public Query(String id, String config) {
            super(id,  SetConfiguration.METHOD);
            this.config = config;
        }

        public String config() {
            return config;
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {
        public Result(String id) {
            super(id, SetConfiguration.METHOD);
        }
    }
}