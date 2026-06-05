package cn.geekcity.xiot.xcp.stanza.iq.device.manager;

import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.List;

/**
 * @author ouyang
 */
public final class GetShadows {

    public static final String METHOD = "urn:xiot:get-shadows";

    private GetShadows() {
    }

    public static final class Query extends IQQuery {
        public static final String DEVICES = "devices";
        private final List<String> devices;

        public Query(String id, List<String> devices) {
            super(id, GetShadows.METHOD);
            this.devices = devices;
        }

        public List<String> devices() {
            return devices;
        }

        public Result result(List<DeviceShadow> shadows) {
            return new Result(this.id(), shadows);
        }
    }

    public static final class Result extends IQResult {
        public static final String DEVICES = "devices";
        private final List<DeviceShadow> shadows;

        public Result(String id, List<DeviceShadow> shadows) {
            super(id, GetShadows.METHOD);
            this.shadows = shadows;
        }

        public List<DeviceShadow> devices() {
            return shadows;
        }
    }
}