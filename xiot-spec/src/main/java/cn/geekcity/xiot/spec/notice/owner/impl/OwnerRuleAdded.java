package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.rule.Rule;

/**
 * @author ouyang
 */
public class OwnerRuleAdded extends OwnerNotice {

    private final Rule rule;

    public OwnerRuleAdded(String appId, String ownerId, String userId, Rule rule) {
        super(appId, ownerId, userId);
        this.rule = rule;
    }

    public OwnerRuleAdded(Long timestamp, String appId, String ownerId, String userId, Rule rule) {
        super(timestamp, appId, ownerId, userId);
        this.rule = rule;
    }

    public Rule rule() {
        return rule;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.RULE_ADDED.toString();
    }
}
