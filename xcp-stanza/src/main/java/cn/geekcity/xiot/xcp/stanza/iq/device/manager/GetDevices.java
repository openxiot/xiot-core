package cn.geekcity.xiot.xcp.stanza.iq.device.manager;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.Collection;

/**
 * @author ouyang
 */
public final class GetDevices {

    public static final String METHOD = "urn:xiot:get-devices";

    private GetDevices() {
    }

    public static final class Query extends IQQuery {

        public Query(String id) {
            super(id, GetDevices.METHOD);
        }

        public Result result(Collection<Device> devices) {
            return new Result(this.id(), devices);
        }
    }

    public static final class Result extends IQResult {
        public static final String DEVICES = "devices";
        private final Collection<Device> devices;

        public Result(String id, Collection<Device> devices) {
            super(id, GetDevices.METHOD);
            this.devices = devices;
        }

        public Collection<Device> devices() {
            return devices;
        }
    }
}