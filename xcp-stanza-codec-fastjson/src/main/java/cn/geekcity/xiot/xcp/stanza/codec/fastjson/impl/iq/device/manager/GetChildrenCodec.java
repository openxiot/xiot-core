package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.manager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.device.DeviceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetChildren;

/**
 * @author ouyang
 */
public class GetChildrenCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetChildren.Query q = (GetChildren.Query) query;
        return new JSONObject().fluentPut(GetChildren.Query.DID, q.did());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetChildren.Result r = (GetChildren.Result) result;
        return new JSONObject().fluentPut(GetChildren.Result.CHILDREN, DeviceCodec.encode(r.children()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        String did = FastJsonUtil.getStringWithDefault(content, GetChildren.Query.DID, "");
        return new GetChildren.Query(id, did);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray array = FastJsonUtil.getArrayWithDefault(content, GetChildren.Result.CHILDREN, null);
        return new GetChildren.Result(id, DeviceCodec.decode(array));
    }
}