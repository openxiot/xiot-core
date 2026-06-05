package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import io.vertx.core.json.JsonObject;

public interface IqCodec {

    JsonObject encode(IQQuery query);

    JsonObject encode(IQResult result);

    IQQuery toQuery(String id, JsonObject content);

    IQResult toResult(String id, JsonObject content);
}