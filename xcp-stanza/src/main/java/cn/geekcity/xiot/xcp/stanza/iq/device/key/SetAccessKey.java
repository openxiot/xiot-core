package cn.geekcity.xiot.xcp.stanza.iq.device.key;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class SetAccessKey {

    public static final String METHOD = "urn:xiot:set-access-key";

    private SetAccessKey(){
    }

    public static final class Query extends IQQuery {

        public static final String KEY = "key";

        private final String key;

        public Query(String id, String key) {
            super(id, SetAccessKey.METHOD);
            this.key = key;
        }

        public String key() {
            return key;
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, SetAccessKey.METHOD);
        }
    }
}