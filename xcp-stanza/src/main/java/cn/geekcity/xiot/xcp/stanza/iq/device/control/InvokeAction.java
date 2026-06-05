package cn.geekcity.xiot.xcp.stanza.iq.device.control;

import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * @author ouyang
 */
public final class InvokeAction {

    public static final String METHOD = "urn:xiot:invoke-action";

    private InvokeAction(){
    }

    public static final class Query extends IQQuery {

        public static final String ACTION = "action";
        private final ActionOperation action;

        public Query(String id, ActionOperation action) {
            super(id, InvokeAction.METHOD);
            this.action = action;
        }

        public ActionOperation action() {
            return action;
        }

        public Result result(ActionOperation Action) {
            return new Result(id(), Action);
        }
    }

    public static final class Result extends IQResult {

        public static final String ACTION = "action";
        private final ActionOperation action;

        public Result(String id, ActionOperation action) {
            super(id, InvokeAction.METHOD);
            this.action = action;
        }

        public ActionOperation action() {
            return action;
        }
    }
}