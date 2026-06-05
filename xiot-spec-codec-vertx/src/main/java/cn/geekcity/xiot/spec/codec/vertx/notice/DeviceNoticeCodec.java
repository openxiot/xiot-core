package cn.geekcity.xiot.spec.codec.vertx.notice;

import cn.geekcity.xiot.spec.codec.vertx.notice.device.*;
import cn.geekcity.xiot.spec.notice.NoticeCodec;
import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.spec.notice.device.impl.*;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class DeviceNoticeCodec extends NoticeCodec<DeviceNotice, JsonObject> {

    @Override
    public String mainType() {
        return "device";
    }

    @Override
    public JsonObject encode(DeviceNotice x) {
        JsonObject o;

        switch (DeviceNoticeType.of(x.subType())) {
            case ACCESSKEY_CHANGED:
                o = DeviceAccessKeyChangedCodec.encode((DeviceAccessKeyChanged) x);
                break;

            case PROPERTY_CHANGED:
                o = DevicePropertyChangedCodec.encode((DevicePropertyChanged) x);
                break;

            case PROPERTIES_CHANGED:
                o = DevicePropertiesChangedCodec.encode((DevicePropertiesChanged) x);
                break;

            case EVENT_OCCURRED:
                o = DeviceEventOccurredCodec.encode((DeviceEventOccurred) x);
                break;

            case CHILDREN_REMOVED:
                o = DeviceChildrenRemovedCodec.encode((DeviceChildrenRemoved) x);
                break;

            case CHILDREN_ADDED:
                o = DeviceChildrenAddedCodec.encode((DeviceChildrenAdded) x);
                break;

            case ROOT_ACTIVE:
                o = DeviceRootActiveCodec.encode((DeviceRootActive) x);
                break;

            case ROOT_INACTIVE:
                o = DeviceRootInactiveCodec.encode((DeviceRootInactive) x);
                break;

            case SUMMARY_CHANGED:
                o = DeviceSummaryChangedCodec.encode((DeviceSummaryChanged) x);
                break;

            default:
                o = new JsonObject();
                break;
        }

        return o;
    }

    @Override
    public DeviceNotice decode(JsonObject object) {
        return decode(object.getString("type"), object.getJsonObject("payload"));
    }

    @Override
    public JsonObject encodeWithType(DeviceNotice event) {
        JsonObject o = new JsonObject();
        o.put("type", event.subType());
        o.put("payload", encode(event));
        return o;
    }

    @Override
    public DeviceNotice decode(String subType, JsonObject object) {
        DeviceNotice x;

        switch (DeviceNoticeType.of(subType)) {
            case ACCESSKEY_CHANGED:
                x = DeviceAccessKeyChangedCodec.decode(object);
                break;

            case PROPERTY_CHANGED:
                x = DevicePropertyChangedCodec.decode(object);
                break;

            case PROPERTIES_CHANGED:
                x = DevicePropertiesChangedCodec.decode(object);
                break;

            case EVENT_OCCURRED:
                x = DeviceEventOccurredCodec.decode(object);
                break;

            case CHILDREN_REMOVED:
                x = DeviceChildrenRemovedCodec.decode(object);
                break;

            case CHILDREN_ADDED:
                x = DeviceChildrenAddedCodec.decode(object);
                break;

            case ROOT_ACTIVE:
                x = DeviceRootActiveCodec.decode(object);
                break;

            case ROOT_INACTIVE:
                x = DeviceRootInactiveCodec.decode(object);
                break;

            case SUMMARY_CHANGED:
                x = DeviceSummaryChangedCodec.decode(object);
                break;

            default:
                throw new IllegalArgumentException("decode failed, subType: " + subType);
        }

        return x;
    }
}
