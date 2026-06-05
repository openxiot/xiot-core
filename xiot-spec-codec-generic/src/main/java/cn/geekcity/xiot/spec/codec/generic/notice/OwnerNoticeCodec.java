package cn.geekcity.xiot.spec.codec.generic.notice;

import cn.geekcity.xiot.spec.codec.generic.notice.owner.*;
import cn.geekcity.xiot.spec.codec.generic.notice.owner.home.OwnerHomeAddedCodec;
import cn.geekcity.xiot.spec.codec.generic.notice.owner.home.OwnerHomeChangedCodec;
import cn.geekcity.xiot.spec.codec.generic.notice.owner.home.OwnerHomeRemovedCodec;
import cn.geekcity.xiot.spec.codec.generic.notice.owner.space.*;
import cn.geekcity.xiot.spec.notice.NoticeCodec;
import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.notice.owner.impl.*;
import cn.geekcity.xiot.spec.notice.owner.impl.home.OwnerHomeAdded;
import cn.geekcity.xiot.spec.notice.owner.impl.home.OwnerHomeChanged;
import cn.geekcity.xiot.spec.notice.owner.impl.home.OwnerHomeRemoved;
import cn.geekcity.xiot.spec.notice.owner.impl.space.*;
import org.json.JSONObject;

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

            case DEVICE_SOMEWHERE_CHANGED:
                o = OwnerDeviceSomewhereChangedCodec.encode((OwnerDeviceSomewhereChanged) x);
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
                o = OwnerRuleTriggeredCodec.encode((OwnerRuleTriggered) x);
                break;

            case RULE_EXECUTED:
                o = OwnerRuleExecutedCodec.encode((OwnerRuleExecuted) x);
                break;

            case HOME_ADDED:
                o = OwnerHomeAddedCodec.encode((OwnerHomeAdded) x);
                break;

            case HOME_REMOVED:
                o = OwnerHomeRemovedCodec.encode((OwnerHomeRemoved) x);
                break;

            case HOME_CHANGED:
                o = OwnerHomeChangedCodec.encode((OwnerHomeChanged) x);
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

            default:
                o = new JSONObject();
                break;
        }

        return o;
    }

    @Override
    public OwnerNotice decode(JSONObject object) {
        return decode(object.getString("type"), object.getJSONObject("payload"));
    }

    @Override
    public JSONObject encodeWithType(OwnerNotice event) {
        JSONObject o = new JSONObject();
        o.put("type", event.subType());
        o.put("payload", encode(event));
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

            case DEVICE_SOMEWHERE_CHANGED:
                x = OwnerDeviceSomewhereChangedCodec.decode(object);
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
                x = OwnerRuleTriggeredCodec.decode(object);
                break;

            case RULE_EXECUTED:
                x = OwnerRuleExecutedCodec.decode(object);
                break;

            case HOME_ADDED:
                x = OwnerHomeAddedCodec.decode(object);
                break;

            case HOME_REMOVED:
                x = OwnerHomeRemovedCodec.decode(object);
                break;

            case HOME_CHANGED:
                x = OwnerHomeChangedCodec.decode(object);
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

            default:
                throw new IllegalArgumentException("decode failed, subType: " + subType);
        }

        return x;
    }
}
