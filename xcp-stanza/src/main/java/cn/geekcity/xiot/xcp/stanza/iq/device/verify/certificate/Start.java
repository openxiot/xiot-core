package cn.geekcity.xiot.xcp.stanza.iq.device.verify.certificate;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
@Deprecated
public final class Start {

    public static final String METHOD = "urn:xiot:start";

    private Start(){
    }

    /**
     * 开始通信，设备告诉云端自己的版本号是多少，设备证书的CommonName字段中携带了DID（DID = 序列号@产品ID）。
     */
    public static final class Query extends IQQuery {
        public static final String VERSION = "version";
        private final int version;
        public Query(String id, int version) {
            super(id, Start.METHOD);
            this.version = version;
        }

        public int version() {
            return version;
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {
        public Result(String id) {
            super(id, Start.METHOD);
        }
    }
}