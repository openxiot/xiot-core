package cn.geekcity.xiot.spec.operation;

import java.util.ArrayList;
import java.util.List;

public class AbstractOperationUtils {

    public static List<AbstractOperation> toList(AbstractOperation operation) {
        List<AbstractOperation> list = new ArrayList<>();

        if (operation instanceof ArrayOperation) {
            for (AbstractOperation o : ((ArrayOperation) operation).operations()) {
                list.addAll(toList(o));
            }
        } else {
            list.add(operation);
        }

        return list;
    }
}
