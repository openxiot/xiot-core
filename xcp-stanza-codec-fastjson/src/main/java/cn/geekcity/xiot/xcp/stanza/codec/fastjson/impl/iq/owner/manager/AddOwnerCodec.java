package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.owner.manager;

import cn.geekcity.xiot.spec.codec.fastjson.ownership.DeviceOwnerCodec;
import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.AddOwner;
import com.alibaba.fastjson.JSONObject;

public class AddOwnerCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        AddOwner.Query q = (AddOwner.Query) query;
        return new JSONObject()
                .fluentPut(AddOwner.Query.OWNER, DeviceOwnerCodec.encode(q.owner()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        DeviceOwner owner = DeviceOwnerCodec.decode(content.getJSONObject(AddOwner.Query.OWNER));
        return new AddOwner.Query(id, owner);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new AddOwner.Result(id);
    }
}