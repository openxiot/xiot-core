package cn.geekcity.xiot.support.codegen.vertx.typedef.controller.operator;

import java.util.function.Function;

import cn.geekcity.xiot.spec.operation.PropertyOperation;
import io.vertx.core.Future;
import io.vertx.core.Promise;

public class PropertySetterWrapper {

    private final String did;
    private final int siid;
    private final Function<PropertyOperation, Future<PropertyOperation>> operator;

    public PropertySetterWrapper(
            String did,
            int siid,
            Function<PropertyOperation, Future<PropertyOperation>> operator
    ) {
        this.did = did;
        this.siid = siid;
        this.operator = operator;
    }

    public Future<Void> call(int iid, Object value) {
        Promise<Void> promise = Promise.promise();

        operator.apply(new PropertyOperation(did, siid, iid, value))
                .onSuccess(x -> {
                    if (x.isNotError()) {
                        promise.complete();
                    } else {
                        promise.fail(x.description());
                    }
                })
                .onFailure(promise::fail);

        return promise.future();
    }
}
