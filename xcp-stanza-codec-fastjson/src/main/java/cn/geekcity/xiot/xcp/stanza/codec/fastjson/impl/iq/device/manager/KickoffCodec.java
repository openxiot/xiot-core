package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.manager;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.Kickoff;

/**
 * @author ouyang
 */
public class KickoffCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        Kickoff.Query q = (Kickoff.Query) query;
        return new JSONObject().fluentPut(Kickoff.Query.DID, q.did());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        String did = FastJsonUtil.getStringWithDefault(content, Kickoff.Query.DID, "");
        return new Kickoff.Query(id, did);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new Kickoff.Result(id);
    }
}