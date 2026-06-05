package cn.geekcity.xiot.support.codegen.vertx.typedef.controlled;

import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.status.Status;
import io.vertx.core.Future;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ActionControlled extends Action {

    private static final String TAG = ActionControlled.class.getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);
    private Function<ActionOperation, Future<ActionOperation>> invoker = null;

    /**
     * 设备抽象类使用的通用读写操作，用来做透传，主要是网关使用。
     */
    private Function<ActionOperation, Future<ActionOperation>> _invoker;

    public ActionControlled(int iid, ActionType type) {
        super(iid, type);
    }

    public ActionControlled(int iid, ActionType type, Map<String, String> description, List<Argument> in, List<Argument> out) {
        super(iid, type, description, in, out);
    }

    public void invoker(Function<ActionOperation, Future<ActionOperation>> _invoker) {
        this.invoker = _invoker;
    }

    /**
     * 设备抽象类使用的通用读写操作，用来做透传，主要是网关使用。
     * @param _invoker invoker
     */
    public void setOperator(
            Function<ActionOperation, Future<ActionOperation>> _invoker
    ) {
        this._invoker = _invoker;
    }

    public Future<ActionOperation> invoke(ActionOperation action) throws IotError {
        logger.debug("invoke: " + action);

        if (invoker != null) {
            return invoker.apply(action);
        } else if (_invoker != null) {
            return _invoker.apply(action);
        } else {
            logger.error("invoke failed, invoker not implemented");
            action.status(Status.INTERNAL_ERROR).description("not implemented");
            return Future.succeededFuture(action);
        }
    }
}
