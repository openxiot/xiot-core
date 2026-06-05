package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.operation.AbstractOperation;

import java.util.List;

public class OwnerRuleExecuted extends OwnerNotice {

    private final String ruleId;
    private final int status;
    private final String description;
    private List<AbstractOperation> operations;

    public OwnerRuleExecuted(String appId, String ownerId, String userId, String ruleId, int status, String description, List<AbstractOperation> operations) {
        super(appId, ownerId, userId);
        this.status = status;
        this.description = description;
        this.ruleId = ruleId;
        this.operations = operations;
    }

    public OwnerRuleExecuted(Long timestamp, String appId, String ownerId, String userId, String ruleId, int status, String description, List<AbstractOperation> operations) {
        super(timestamp, appId, ownerId, userId);
        this.status = status;
        this.description = description;
        this.ruleId = ruleId;
        this.operations = operations;
    }

    public String ruleId() {
        return ruleId;
    }

    public int status() {
        return status;
    }

    public String description() {
        return description;
    }

    public List<AbstractOperation> operations() {
        return operations;
    }

    public OwnerRuleExecuted operations(List<AbstractOperation> operations) {
        this.operations = operations;
        return this;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.RULE_EXECUTED.toString();
    }
}
