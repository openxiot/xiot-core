package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.operation.AbstractOperation;

import java.util.*;

/**
 * @author ouyang
 */
public final class OperationIntentHelper {

    private OperationIntentHelper() {
    }

    public static <T extends AbstractOperation> Collection<OperationIntent<T>> from(Collection<T> list, OperationIntentType type) {
        Map<String, OperationIntent<T>> intents = new HashMap<>();

        for (T o : list) {
            OperationIntent<T> intent = intents.get(o.did());
            if (intent == null) {
                intent = new OperationIntent<>(o.did(), type);
                intents.put(o.did(), intent);
            }

            intent.operations().add(o);
        }

        return intents.values();
    }

    public static <T extends AbstractOperation> OperationIntent<T> from(T operation, OperationIntentType type) {
        OperationIntent<T> intent = new OperationIntent<>(operation.did(), type);
        intent.operations().add(operation);
        return intent;
    }

    public static <T extends AbstractOperation> Collection<T> to(Collection<OperationIntent<T>> intents) {
        List<T> operations = new ArrayList<>();

        for (OperationIntent<T> intent : intents) {
            if (intent.isCompleted()) {
                operations.addAll(intent.operations());
            }
        }

        return operations;
    }

    public static <T extends AbstractOperation> List<T> to(OperationIntent<T> intent) {
        return intent.operations();
    }
}
