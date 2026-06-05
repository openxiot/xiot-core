package cn.geekcity.xiot.support.codegen.vertx.typedef.controller.operator;

import java.util.Map;
import java.util.function.Function;

import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import io.vertx.core.Future;
import io.vertx.core.Promise;

public class ActionInvokerWrapper {

    private final String did;
    private final int siid;
    private final Function<ActionOperation, Future<ActionOperation>> operator;

    public ActionInvokerWrapper(
            String did,
            int siid,
            Function<ActionOperation, Future<ActionOperation>> operator
    ) {
        this.did = did;
        this.siid = siid;
        this.operator = operator;
    }

    public Future<Map<Integer, ArgumentOperation>> call(int iid, Map<Integer, ArgumentOperation> arguments) {
        Promise<Map<Integer, ArgumentOperation>> promise = Promise.promise();

        ActionOperation operation = new ActionOperation(did, siid, iid);
        operation.in(arguments.values());

        operator.apply(operation)
                .onSuccess(x -> {
                    if (x.isNotError()) {
                        promise.complete(x.out());
                    } else {
                        promise.fail(x.description());
                    }
                })
                .onFailure(promise::fail);

        return promise.future();
    }
}
