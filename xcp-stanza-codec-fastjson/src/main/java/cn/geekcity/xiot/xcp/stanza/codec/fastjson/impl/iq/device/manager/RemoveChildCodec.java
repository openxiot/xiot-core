package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.manager;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.RemoveChild;

/**
 * @author ouyang
 */
@Deprecated
public class RemoveChildCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        RemoveChild.Query q = (RemoveChild.Query) query;
        return new JSONObject()
                .fluentPut(RemoveChild.Query.DID, q.did())
                .fluentPut(RemoveChild.Query.CHILD, q.childId());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        String did = FastJsonUtil.getStringWithDefault(content, RemoveChild.Query.DID, "");
        String child = FastJsonUtil.getStringWithDefault(content, RemoveChild.Query.CHILD, "");
        return new RemoveChild.Query(id, did, child);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new RemoveChild.Result(id);
    }
}