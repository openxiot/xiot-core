package cn.geekcity.xiot.xcp.stanza.iq.basic;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class Byebye {

    public static final String METHOD = "urn:xiot:bye-bye";

    private Byebye(){
    }

    public static final class Query extends IQQuery {

        public Query(String id) {
            super(id, Byebye.METHOD);
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, Byebye.METHOD);
        }
    }
}