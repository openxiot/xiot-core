package cn.geekcity.xiot.xcp.stanza.iq.other.config;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
@Deprecated
public final class GetConfiguration {

    public static final String METHOD = "urn:xiot:get-config";

    private GetConfiguration(){
    }

    public static final class Query extends IQQuery {
        public Query(String id) {
            super(id,  GetConfiguration.METHOD);
        }

        public Result result(String config) {
            return new Result(this.id(), config);
        }
    }

    public static final class Result extends IQResult {
        public static final String CONFIG = "config";
        private final String config;

        public Result(String id, String config) {
            super(id, GetConfiguration.METHOD);
            this.config = config;
        }

        public String config() {
            return config;
        }
    }
}