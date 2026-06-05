package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.spec.status.AbstractStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class OperationIntent<T extends AbstractOperation> extends GetSummaryIntent {

    private OperationIntentType type;
    private final List<T> operations = new ArrayList<>();

    public OperationIntent(String did) {
        super(did);
    }

    public OperationIntent(String did, OperationIntentType type) {
        super(did);
        this.type = type;
    }

    public OperationIntent(String did, AbstractStatus status) {
        super(did, status);
    }

    public OperationIntent(String did, String token, String platformId) {
        super(did, token, platformId);
    }

    public OperationIntent(String did, int status, String description) {
        super(did, status, description);
    }

    public OperationIntent(String did, Collection<T> operations) {
        super(did);

        if (operations != null) {
            this.operations.addAll(operations);
        }
    }

    public OperationIntent(String did, String token, Collection<T> operations) {
        super(did, token);

        if (operations != null) {
            this.operations.addAll(operations);
        }
    }

    public OperationIntentType type() {
        return type;
    }

    public OperationIntent<T> type(OperationIntentType type) {
        this.type = type;
        return this;
    }

    public List<T> operations() {
        return operations;
    }

    public OperationIntent<T> operations(Collection<T> operations) {
        this.operations.clear();

        if (operations != null) {
            this.operations.addAll(operations);
        }

        return this;
    }

    @Override
    public int status() {
        return super.status();
    }

    @Override
    public OperationIntent<T> status(int status) {
        super.status(status);
        return this;
    }

    @Override
    public String description() {
        return super.description();
    }

    @Override
    public OperationIntent<T> description(String description) {
        super.description(description);
        return this;
    }
}
