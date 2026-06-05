package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.owner;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.TakeOwnership;

@Deprecated
public class TakeOwnershipCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        TakeOwnership.Query q = (TakeOwnership.Query) query;
        return new JSONObject().fluentPut(TakeOwnership.Query.DATA, q.data());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new TakeOwnership.Query(id, FastJsonUtil.getStringWithDefault(content, TakeOwnership.Query.DATA, ""));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new TakeOwnership.Result(id);
    }
}