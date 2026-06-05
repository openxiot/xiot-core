package cn.geekcity.xiot.spec.rule.listener;

import cn.geekcity.xiot.spec.operation.AbstractOperation;

import java.util.List;

public interface RuleExecutionListener {

    void onTriggered(String ruleId, AbstractOperation trigger);

    void onExecuted(String ruleId, int status, String description, List<AbstractOperation> operations);
}
