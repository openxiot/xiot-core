package cn.geekcity.xiot.xcp.stanza.iq.device.control;

import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class SetProperty {

    public static final String METHOD = "urn:xiot:set-property";

    private SetProperty(){
    }

    public static final class Query extends IQQuery {

        public static final String PROPERTY = "property";
        private final PropertyOperation property;

        public Query(String id, PropertyOperation property) {
            super(id, SetProperty.METHOD);
            this.property = property;
        }

        public PropertyOperation property() {
            return property;
        }

        public Result result(PropertyOperation property) {
            return new Result(id(), property);
        }
    }

    public static final class Result extends IQResult {

        public static final String PROPERTY = "property";
        private final PropertyOperation property;

        public Result(String id, PropertyOperation property) {
            super(id, SetProperty.METHOD);
            this.property = property;
        }

        public PropertyOperation property() {
            return property;
        }
    }
}