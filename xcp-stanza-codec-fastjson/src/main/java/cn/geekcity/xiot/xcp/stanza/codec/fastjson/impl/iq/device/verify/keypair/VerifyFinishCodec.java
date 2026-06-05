package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.verify.keypair;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;

public class VerifyFinishCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        VerifyFinish.Query q = (VerifyFinish.Query) query;

        return new JSONObject()
                .fluentPut(VerifyFinish.Query.DEVICE_ID, q.deviceId())
                .fluentPut(VerifyFinish.Query.DEVICE_TYPE, q.deviceType())
                .fluentPut(VerifyFinish.Query.SIGNATURE, q.signature())
                .fluentPut(VerifyFinish.Query.CODEC, q.codec());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new VerifyFinish.Query(id,
                content.getString(VerifyFinish.Query.DEVICE_ID),
                content.getString(VerifyFinish.Query.DEVICE_TYPE),
                content.getString(VerifyFinish.Query.SIGNATURE),
                FastJsonUtil.getIntWithDefault(content, VerifyFinish.Query.CODEC, -1));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new VerifyFinish.Result(id);
    }
}