package cn.geekcity.xiot.xcp.stanza.codec.generic.impl;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import org.json.JSONObject;

public interface IqCodec {

    JSONObject encode(IQQuery query);

    JSONObject encode(IQResult result);

    IQQuery toQuery(String id, JSONObject content);

    IQResult toResult(String id, JSONObject content);
}