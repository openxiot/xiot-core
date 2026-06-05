package cn.geekcity.xiot.xcp.stanza.iq.device.control;

import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public final class InvokeActions {

    public static final String METHOD = "urn:xiot:invoke-actions";

    private InvokeActions(){
    }

    public static final class Query extends IQQuery {
        public static final String ACTIONS = "actions";
        private final List<ActionOperation> actions = new ArrayList<>();

        public Query(String id, List<ActionOperation> actions) {
            super(id, InvokeActions.METHOD);
            this.actions.addAll(actions);
        }

        public List<ActionOperation> actions() {
            return actions;
        }

        public Result result(Collection<ActionOperation> actions) {
            return new Result(id(), actions);
        }
    }

    public static final class Result extends IQResult {
        public static final String ACTIONS = "actions";
        private final List<ActionOperation> actions = new ArrayList<>();

        public Result(String id, Collection<ActionOperation> actions) {
            super(id, InvokeActions.METHOD);
            this.actions.addAll(actions);
        }

        public List<ActionOperation> actions() {
            return actions;
        }
    }
}