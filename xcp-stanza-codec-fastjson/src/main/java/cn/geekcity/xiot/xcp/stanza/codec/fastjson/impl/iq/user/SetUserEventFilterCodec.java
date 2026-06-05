package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.user;

import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.user.SetUserEventFilter;
import com.alibaba.fastjson.JSONObject;

public class SetUserEventFilterCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetUserEventFilter.Query q = (SetUserEventFilter.Query) query;
        return new JSONObject().fluentPut(SetUserEventFilter.Query.SPACE_ID, q.spaceId());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new SetUserEventFilter.Query(id, content.getString(SetUserEventFilter.Query.SPACE_ID));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new SetUserEventFilter.Result(id);
    }
}
