package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

public interface IqCodec {

    JSONObject encode(IQQuery query);

    JSONObject encode(IQResult result);

    IQQuery toQuery(String id, JSONObject content);

    IQResult toResult(String id, JSONObject content);
}