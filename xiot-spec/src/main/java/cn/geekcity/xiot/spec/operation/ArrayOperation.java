package cn.geekcity.xiot.spec.operation;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public class ArrayOperation extends AbstractOperation {

    private List<AbstractOperation> operations = new ArrayList<>();

    public ArrayOperation() {
    }

    public ArrayOperation(List<AbstractOperation> operations) {
        this.operations = operations;
    }

    public List<AbstractOperation> operations() {
        return operations;
    }

    public ArrayOperation operations(List<AbstractOperation> operations) {
        this.operations = operations;
        return this;
    }

    @Override
    public String toString() {
        return toString(true, false);
    }

    @Override
    public String toString(boolean pretty, boolean tab) {
        return "unimplemented";
    }
}