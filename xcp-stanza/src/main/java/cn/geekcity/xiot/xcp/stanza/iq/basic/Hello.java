package cn.geekcity.xiot.xcp.stanza.iq.basic;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class Hello {

    public static final String METHOD = "urn:xiot:hello";

    private Hello(){
    }

    public static final class Query extends IQQuery {

        public Query(String id) {
            super(id, Hello.METHOD);
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, Hello.METHOD);
        }
    }
}