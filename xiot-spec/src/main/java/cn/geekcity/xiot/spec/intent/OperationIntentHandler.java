package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.spec.status.Status;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class OperationIntentHandler {

    private OperationIntentHandler() {
    }

    public static <T extends AbstractOperation> void failure(OperationIntent<T> intent, Throwable cause) {
        for (AbstractOperation o : intent.operations()) {
            if (o.isNotError()) {
                o.status(Status.INTERNAL_ERROR).description("internal error: " + cause.getMessage());
            }
        }
    }

    public static <T extends AbstractOperation> void failure(OperationIntent<T> intent, int status, String description) {
        for (AbstractOperation p : intent.operations()) {
            if (p.isNotError()) {
                p.status(status).description(description);
            }
        }
    }
}
