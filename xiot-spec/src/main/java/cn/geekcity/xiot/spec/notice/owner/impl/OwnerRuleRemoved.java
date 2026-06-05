package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;

public class OwnerRuleRemoved extends OwnerNotice {

    private final String ruleId;

    public OwnerRuleRemoved(String appId, String ownerId, String userId, String ruleId) {
        super(appId, ownerId, userId);
        this.ruleId = ruleId;
    }

    public OwnerRuleRemoved(Long timestamp, String appId, String ownerId, String userId, String ruleId) {
        super(timestamp, appId, ownerId, userId);
        this.ruleId = ruleId;
    }

    public String ruleId() {
        return ruleId;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.RULE_REMOVED.toString();
    }
}
