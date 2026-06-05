package cn.geekcity.xiot.xcp.stanza.iq.device.key;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class GetAccessKey {

    public static final String METHOD = "urn:xiot:get-access-key";

    private GetAccessKey() {
    }

    public static final class Query extends IQQuery {

        public Query(String id) {
            super(id, GetAccessKey.METHOD);
        }

        public Result result(String key) {
            return new Result(this.id(), key);
        }
    }

    public static final class Result extends IQResult {
        public static final String KEY = "key";
        private final String key;

        public Result(String id, String key) {
            super(id, GetAccessKey.METHOD);
            this.key = key;
        }

        public String key() {
            return key;
        }
    }
}