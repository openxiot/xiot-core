package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;

public class OwnerRuleTriggered extends OwnerNotice {

    private final String ruleId;

    public OwnerRuleTriggered(String appId, String ownerId, String userId, String ruleId) {
        super(appId, ownerId, userId);
        this.ruleId = ruleId;
    }

    public OwnerRuleTriggered(Long timestamp, String appId, String ownerId, String userId, String ruleId) {
        super(timestamp, appId, ownerId, userId);
        this.ruleId = ruleId;
    }

    public String ruleId() {
        return ruleId;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.RULE_TRIGGERED.toString();
    }
}
