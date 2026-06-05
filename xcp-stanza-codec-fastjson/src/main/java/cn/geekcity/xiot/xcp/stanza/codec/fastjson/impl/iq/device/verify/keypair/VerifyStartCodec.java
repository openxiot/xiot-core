package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.verify.keypair;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;

public class VerifyStartCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        VerifyStart.Query q = (VerifyStart.Query) query;
        return new JSONObject().fluentPut(VerifyStart.Query.PUBLIC_KEY, q.publicKey());
    }

    @Override
    public JSONObject encode(IQResult result) {
        VerifyStart.Result r = (VerifyStart.Result) result;
        return new JSONObject()
                .fluentPut(VerifyStart.Result.PUBLIC_KEY, r.publicKey())
                .fluentPut(VerifyStart.Result.SIGNATURE, r.signature());
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new VerifyStart.Query(id, FastJsonUtil.getStringWithDefault(content, VerifyStart.Query.PUBLIC_KEY, null));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new VerifyStart.Result(id,
                FastJsonUtil.getStringWithDefault(content, VerifyStart.Result.PUBLIC_KEY, null),
                FastJsonUtil.getStringWithDefault(content, VerifyStart.Result.SIGNATURE, null));
    }
}