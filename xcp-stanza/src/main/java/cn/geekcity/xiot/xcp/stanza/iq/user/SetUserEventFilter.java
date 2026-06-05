package cn.geekcity.xiot.xcp.stanza.iq.user;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * 设置用户的事件过滤器（用在业务侧，业务的app选择家庭后，可以调用此请求，只接收指定空间的事件）
 */
public final class SetUserEventFilter {

    public static final String METHOD = "urn:xiot:set-user-event-filter";

    private SetUserEventFilter() {
    }

    public static final class Query extends IQQuery {
        public static final String SPACE_ID = "spaceId";
        private final String spaceId;

        public Query(String id, String spaceId) {
            super(id, SetUserEventFilter.METHOD);
            this.spaceId = spaceId;
        }

        public String spaceId() {
            return spaceId;
        }

        public Result result() {
            return new Result(this.id());
        }
    }

    public static final class Result extends IQResult {

        public Result(String id) {
            super(id, SetUserEventFilter.METHOD);
        }
    }
}