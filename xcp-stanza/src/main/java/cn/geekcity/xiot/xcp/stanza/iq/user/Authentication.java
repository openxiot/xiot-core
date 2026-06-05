package cn.geekcity.xiot.xcp.stanza.iq.user;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

@Deprecated
public class Authentication {

    public static final String METHOD = "urn:xiot:authentication";

    private Authentication() {
    }

    public static final class Query extends IQQuery {
        public static final String ACCESS_TOKEN = "access-token";
        private final String accessToken;

        public String accessToken() {
            return accessToken;
        }

        public Query(String id, String accessToken) {
            super(id, Authentication.METHOD);
            this.accessToken = accessToken;
        }
    }

    public static final class Result extends IQResult {
        public Result(String id) {
            super(id, Authentication.METHOD);
        }
    }
}