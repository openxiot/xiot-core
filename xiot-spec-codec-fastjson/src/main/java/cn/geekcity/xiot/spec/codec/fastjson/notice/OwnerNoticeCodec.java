package cn.geekcity.xiot.spec.codec.fastjson.notice;

import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.*;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.*;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.devices.OwnerSpaceDeviceAddedCodec;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.devices.OwnerSpaceDeviceRemovedCodec;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.devices.OwnerSpaceDeviceChangedCodec;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.rules.OwnerSpaceRuleAddedCodec;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.rules.OwnerSpaceRuleRemovedCodec;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.rules.OwnerSpaceRuleChangedCodec;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.users.OwnerSpaceUserAddedCodec;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.users.OwnerSpaceUserRemovedCodec;
import cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.users.OwnerSpaceUserChangedCodec;
import cn.geekcity.xiot.spec.notice.NoticeCodec;
import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.notice.owner.impl.*;
import cn.geekcity.xiot.spec.notice.owner.impl.space.*;
import cn.geekcity.xiot.spec.notice.owner.impl.space.devices.OwnerSpaceDeviceAdded;
import cn.geekcity.xiot.spec.notice.owner.impl.space.devices.OwnerSpaceDeviceRemoved;
import cn.geekcity.xiot.spec.notice.owner.impl.space.devices.OwnerSpaceDeviceChanged;
import cn.geekcity.xiot.spec.notice.owner.impl.space.rules.OwnerSpaceRuleAdded;
import cn.geekcity.xiot.spec.notice.owner.impl.space.rules.OwnerSpaceRuleRemoved;
import cn.geekcity.xiot.spec.notice.owner.impl.space.rules.OwnerSpaceRuleChanged;
import cn.geekcity.xiot.spec.notice.owner.impl.space.users.OwnerSpaceUserAdded;
import cn.geekcity.xiot.spec.notice.owner.impl.space.users.OwnerSpaceUserRemoved;
import cn.geekcity.xiot.spec.notice.owner.impl.space.users.OwnerSpaceUserChanged;
import com.alibaba.fastjson.JSONObject;

/**
 * @author ouyang
 */
public class OwnerNoticeCodec extends NoticeCodec<OwnerNotice, JSONObject> {

    @Override
    public String mainType() {
        return "owner";
    }

    @Override
    public JSONObject encode(OwnerNotice x) {
        JSONObject o;

        switch (OwnerNoticeType.of(x.subType())) {
            case DEVICE_ADDED:
                o = OwnerDeviceAddedCodec.encode((OwnerDeviceAdded) x);
                break;

            case DEVICE_REMOVED:
                o = OwnerDeviceRemovedCodec.encode((OwnerDeviceRemoved) x);
                break;

            case DEVICE_SUMMARY_CHANGED:
                o = OwnerDeviceSummaryChangedCodec.encode((OwnerDeviceSummaryChanged) x);
                break;

            case DEVICE_PROPERTIES_CHANGED:
                o = OwnerPropertiesChangedCodec.encode((OwnerPropertiesChanged) x);
                break;

            case DEVICE_EVENT_OCCURRED:
                o = OwnerEventOccurredCodec.encode((OwnerEventOccurred) x);
                break;

            case OWNERSHIP_TAKEN:
                o = OwnershipTakenCodec.encode((OwnershipTaken) x);
                break;

            case OWNERSHIP_DISCLAIMED:
                o = OwnershipDisclaimedCodec.encode((OwnershipDisclaimed) x);
                break;

            case RULE_ADDED:
                o = OwnerRuleAddedCodec.encode((OwnerRuleAdded) x);
                break;

            case RULE_REMOVED:
                o = OwnerRuleRemovedCodec.encode((OwnerRuleRemoved) x);
                break;

            case RULE_CHANGED:
                o = OwnerRuleChangedCodec.encode((OwnerRuleChanged) x);
                break;

            case RULE_TRIGGERED:
                o = OwnerRuleIdTriggeredCodec.encode((OwnerRuleTriggered) x);
                break;

            case RULE_EXECUTED:
                o = OwnerRuleExecutedCodec.encode((OwnerRuleExecuted) x);
                break;

            case SPACE_ADDED:
                o = OwnerSpaceAddedCodec.encode((OwnerSpaceAdded) x);
                break;

            case SPACE_REMOVED:
                o = OwnerSpaceRemovedCodec.encode((OwnerSpaceRemoved) x);
                break;

            case SPACE_CHANGED:
                o = OwnerSpaceChangedCodec.encode((OwnerSpaceChanged) x);
                break;


            case SPACES_INDEX_CHANGED:
                o = OwnerSpacesIndexChangedCodec.encode((OwnerSpacesIndexChanged) x);
                break;

            case SPACE_DEVICE_ADDED:
                o = OwnerSpaceDeviceAddedCodec.encode((OwnerSpaceDeviceAdded) x);
                break;

            case SPACE_DEVICE_REMOVED:
                o = OwnerSpaceDeviceRemovedCodec.encode((OwnerSpaceDeviceRemoved) x);
                break;

            case SPACE_DEVICE_CHANGED:
                o = OwnerSpaceDeviceChangedCodec.encode((OwnerSpaceDeviceChanged) x);
                break;

            case SPACE_RULE_ADDED:
                o = OwnerSpaceRuleAddedCodec.encode((OwnerSpaceRuleAdded) x);
                break;

            case SPACE_RULE_REMOVED:
                o = OwnerSpaceRuleRemovedCodec.encode((OwnerSpaceRuleRemoved) x);
                break;

            case SPACE_RULE_CHANGED:
                o = OwnerSpaceRuleChangedCodec.encode((OwnerSpaceRuleChanged) x);
                break;

            case SPACE_USER_ADDED:
                o = OwnerSpaceUserAddedCodec.encode((OwnerSpaceUserAdded) x);
                break;

            case SPACE_USER_REMOVED:
                o = OwnerSpaceUserRemovedCodec.encode((OwnerSpaceUserRemoved) x);
                break;

            case SPACE_USER_CHANGED:
                o = OwnerSpaceUserChangedCodec.encode((OwnerSpaceUserChanged) x);
                break;

            default:
                o = new JSONObject();
                break;
        }

        return o;
    }

    @Override
    public OwnerNotice decode(String subType, JSONObject object) {
        OwnerNotice x;

        switch (OwnerNoticeType.of(subType)) {
            case DEVICE_ADDED:
                x = OwnerDeviceAddedCodec.decode(object);
                break;

            case DEVICE_REMOVED:
                x = OwnerDeviceRemovedCodec.decode(object);
                break;

            case DEVICE_SUMMARY_CHANGED:
                x = OwnerDeviceSummaryChangedCodec.decode(object);
                break;

            case DEVICE_PROPERTIES_CHANGED:
                x = OwnerPropertiesChangedCodec.decode(object);
                break;

            case DEVICE_EVENT_OCCURRED:
                x = OwnerEventOccurredCodec.decode(object);
                break;

            case OWNERSHIP_TAKEN:
                x = OwnershipTakenCodec.decode(object);
                break;

            case OWNERSHIP_DISCLAIMED:
                x = OwnershipDisclaimedCodec.decode(object);
                break;

            case RULE_ADDED:
                x = OwnerRuleAddedCodec.decode(object);
                break;

            case RULE_REMOVED:
                x = OwnerRuleRemovedCodec.decode(object);
                break;

            case RULE_CHANGED:
                x = OwnerRuleChangedCodec.decode(object);
                break;

            case RULE_TRIGGERED:
                x = OwnerRuleIdTriggeredCodec.decode(object);
                break;

            case RULE_EXECUTED:
                x = OwnerRuleExecutedCodec.decode(object);
                break;

            case SPACE_ADDED:
                x = OwnerSpaceAddedCodec.decode(object);
                break;

            case SPACE_REMOVED:
                x = OwnerSpaceRemovedCodec.decode(object);
                break;

            case SPACE_CHANGED:
                x = OwnerSpaceChangedCodec.decode(object);
                break;


            case SPACES_INDEX_CHANGED:
                x = OwnerSpacesIndexChangedCodec.decode(object);
                break;

            case SPACE_DEVICE_ADDED:
                x = OwnerSpaceDeviceAddedCodec.decode(object);
                break;

            case SPACE_DEVICE_REMOVED:
                x = OwnerSpaceDeviceRemovedCodec.decode(object);
                break;

            case SPACE_DEVICE_CHANGED:
                x = OwnerSpaceDeviceChangedCodec.decode(object);
                break;

            case SPACE_RULE_ADDED:
                x = OwnerSpaceRuleAddedCodec.decode(object);
                break;

            case SPACE_RULE_REMOVED:
                x = OwnerSpaceRuleRemovedCodec.decode(object);
                break;

            case SPACE_RULE_CHANGED:
                x = OwnerSpaceRuleChangedCodec.decode(object);
                break;

            case SPACE_USER_ADDED:
                x = OwnerSpaceUserAddedCodec.decode(object);
                break;

            case SPACE_USER_REMOVED:
                x = OwnerSpaceUserRemovedCodec.decode(object);
                break;

            case SPACE_USER_CHANGED:
                x = OwnerSpaceUserChangedCodec.decode(object);
                break;

            default:
                throw new IllegalArgumentException("decode failed, subType: " + subType);
        }

        return x;
    }
}
