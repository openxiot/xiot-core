package cn.geekcity.xiot.support.codegen.vertx.typedef.rule.status.impl;

import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.support.codegen.vertx.typedef.rule.status.RuleStatus;

import java.util.List;

public class RuleExecuted implements RuleStatus {

    private int status;
    private String description;
    private List<AbstractOperation> operations;

    public RuleExecuted(int status, String description, List<AbstractOperation> operations) {
        this.status = status;
        this.description = description;
        this.operations = operations;
    }

    public int status() {
        return status;
    }

    public void status(int status) {
        this.status = status;
    }

    public String description() {
        return description;
    }

    public void description(String description) {
        this.description = description;
    }

    public List<AbstractOperation> operations() {
        return operations;
    }

    public void operations(List<AbstractOperation> operations) {
        this.operations = operations;
    }
}
