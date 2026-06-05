package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.summary.SummaryCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceSummaryChanged;

/**
 * @author ouyang
 */
public final class DeviceSummaryChangedCodec {

    private DeviceSummaryChangedCodec() {
    }

    public static JSONObject encode(DeviceSummaryChanged x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("summary", SummaryCodec.encode(x.summary()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceSummaryChanged decode(JSONObject o) {
        String did = FastJsonUtil.getStringWithDefault(o, "did", "");
        JSONObject summary = o.getJSONObject("summary");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new DeviceSummaryChanged(timestamp, did).summary(SummaryCodec.decode(summary));
    }
}
