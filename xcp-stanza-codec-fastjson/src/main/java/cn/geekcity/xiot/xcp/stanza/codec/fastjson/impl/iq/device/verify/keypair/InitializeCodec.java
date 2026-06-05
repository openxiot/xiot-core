package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.verify.keypair;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;

public class InitializeCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        Initialize.Query q = (Initialize.Query) query;
        return new JSONObject()
                .fluentPut(Initialize.Query.VERSION, q.version())
                .fluentPut(Initialize.Query.AUTHENTICATION, q.authentication());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        if (content == null) {
            throw new IllegalArgumentException("content is null");
        }

        String version = FastJsonUtil.getStringWithDefault(content, Initialize.Query.VERSION, null);
        String auth = FastJsonUtil.getStringWithDefault(content, Initialize.Query.AUTHENTICATION, null);

        return new Initialize.Query(id, version, auth);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new Initialize.Result(id);
    }
}