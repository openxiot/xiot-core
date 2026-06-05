package cn.geekcity.xiot.support.codegen.vertx.typedef.rule.status.impl;

import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.support.codegen.vertx.typedef.rule.status.RuleStatus;

public class RuleTriggered implements RuleStatus {

    private AbstractOperation trigger;

    public RuleTriggered(AbstractOperation trigger) {
        this.trigger = trigger;
    }

    public AbstractOperation trigger() {
        return trigger;
    }

    public void trigger(AbstractOperation trigger) {
        this.trigger = trigger;
    }
}
