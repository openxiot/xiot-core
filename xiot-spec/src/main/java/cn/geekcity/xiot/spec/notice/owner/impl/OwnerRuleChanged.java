package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.rule.Rule;
import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;

/**
 * @author ouyang
 */
public class OwnerRuleChanged extends OwnerNotice {

    private final Rule rule;

    public OwnerRuleChanged(String appId, String ownerId, String userId, Rule rule) {
        super(appId, ownerId, userId);
        this.rule = rule;
    }

    public OwnerRuleChanged(Long timestamp, String appId, String ownerId, String userId, Rule rule) {
        super(timestamp, appId, ownerId, userId);
        this.rule = rule;
    }

    public Rule rule() {
        return rule;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.RULE_CHANGED.toString();
    }
}
