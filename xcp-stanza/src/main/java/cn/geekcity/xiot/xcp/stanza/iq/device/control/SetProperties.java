package cn.geekcity.xiot.xcp.stanza.iq.device.control;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.spec.operation.PropertyOperation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public final class SetProperties {

    public static final String METHOD = "urn:xiot:set-properties";

    private SetProperties(){
    }

    public static final class Query extends IQQuery {
        public static final String PROPERTIES = "properties";
        private final List<PropertyOperation> properties = new ArrayList<>();

        public Query(String id, List<PropertyOperation> properties) {
            super(id, SetProperties.METHOD);
            this.properties.addAll(properties);
        }

        public List<PropertyOperation> properties() {
            return properties;
        }

        public Result result(Collection<PropertyOperation> properties) {
            return new Result(this.id(), properties);
        }
    }

    public static final class Result extends IQResult {
        public static final String PROPERTIES = "properties";
        private final List<PropertyOperation> properties = new ArrayList<>();

        public Result(String id, Collection<PropertyOperation> list) {
            super(id, SetProperties.METHOD);
            this.properties.addAll(list);
        }

        public List<PropertyOperation> properties() {
            return properties;
        }
    }
}