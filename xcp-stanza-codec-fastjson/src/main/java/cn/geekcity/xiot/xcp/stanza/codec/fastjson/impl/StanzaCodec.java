package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.iq.*;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class StanzaCodec {

    private final Map<String, IqCodec> iqCodecs = new HashMap<>();
    private final Map<String, MessageCodec> messageCodecs = new HashMap<>();

    public StanzaCodec() {
        StanzaCodecInitializer.init(this);
    }

    public Map<String, IqCodec> IQCodecs() {
        return iqCodecs;
    }

    public Map<String, MessageCodec> MessageCodecs() {
        return messageCodecs;
    }

    public Stanza decode(JSONObject object) {
        JSONObject iq = FastJsonUtil.getJsonWithDefault(object, Stanza.IQ, null);
        if (iq != null) {
            return decodeIQ(iq);
        }

        JSONObject message = FastJsonUtil.getJsonWithDefault(object, Stanza.MESSAGE, null);
        if (message != null) {
            return decodeMessage(message);
        }

        throw new IllegalArgumentException("invalid stanza: " + object);
    }

    private Message<? extends Notice> decodeMessage(JSONObject object) {
        String id = FastJsonUtil.getStringWithDefault(object, Message.ID, "");
        String topic = FastJsonUtil.getStringWithDefault(object, Message.TOPIC, "");
        String type = FastJsonUtil.getStringWithDefault(object, Message.TYPE, "");
        JSONObject payload = FastJsonUtil.getJsonWithDefault(object, Message.PAYLOAD, null);

        MessageCodec codec = messageCodecs.get(topic);
        if (codec != null) {
            return codec.decode(id, type, payload);
        }

        throw new IllegalArgumentException("invalid message: " + topic);
    }

    private IQ decodeIQ(JSONObject object) {
        String id = FastJsonUtil.getStringWithDefault(object, IQ.ID, "");
        String type = FastJsonUtil.getStringWithDefault(object, IQ.TYPE, "");
        String method = FastJsonUtil.getStringWithDefault(object, IQ.METHOD, "");
        JSONObject content = FastJsonUtil.getJsonWithDefault(object, IQ.CONTENT, null);

        switch (IQType.from(type)) {
            case QUERY:
                return decodeQuery(id, method, content);

            case RESULT:
                return decodeResult(id, method, content);

            case ERROR:
                if (content != null) {
                    int status = content.getInteger(IQError.STATUS);
                    String description = content.getString(IQError.DESCRIPTION);
                    return new IQError(id, status, description);
                } else {
                    throw new IllegalArgumentException("IQError invalid: no content");
                }

            default:
                throw new IllegalArgumentException("IQType invalid: " + type);
        }
    }

    public IQ decodeQuery(String id, String method, JSONObject content) {
        IQQuery query;

        IqCodec codec = iqCodecs.get(method);
        if (codec != null) {
            query = codec.toQuery(id, content);
        } else {
            query = new IQQuery(id, method, content);
        }

        return query;
    }

    public IQ decodeResult(String id, String method, JSONObject content) {
        IQResult result;

        IqCodec codec = iqCodecs.get(method);
        if (codec != null) {
            result = codec.toResult(id, content);
        } else {
            result = new IQResult(id, method, content);
        }

        return result;
    }

    public JSONObject encode(Stanza stanza) {
        if (stanza instanceof IQ) {
            return encode((IQ) stanza);
        }

        if (stanza instanceof Message) {
            return encode((Message<? extends Notice>) stanza);
        }

        throw new IllegalArgumentException("stanza invalid: " + stanza.getClass().getSimpleName());
    }

    private JSONObject encode(Message<? extends Notice> message) {
        MessageCodec codec = messageCodecs.get(message.topic());
        if (codec == null) {
            throw new IllegalArgumentException("MessageCodec not found: " + message.topic());
        }

        JSONObject object = new JSONObject();
        object.put(Message.ID, message.id());
        object.put(Message.TOPIC, message.topic());
        object.put(Message.TYPE, message.type());

        JSONObject payload = codec.encode(message);
        if (payload != null) {
            object.put(Message.PAYLOAD, payload);
        }

        JSONObject root = new JSONObject();
        root.put(Stanza.MESSAGE, object);
        return root;
    }

    private JSONObject encode(IQ iq) {
        if (iq instanceof IQQuery) {
            return encodeQuery((IQQuery) iq);
        }

        if (iq instanceof IQResult) {
            return encodeResult((IQResult) iq);
        }

        if (iq instanceof IQError) {
            return encodeError((IQError) iq);
        }

        throw new IllegalArgumentException("IQ invalid: " + iq.getClass().getSimpleName());
    }

    private JSONObject encodeQuery(IQQuery query) {
        JSONObject root = new JSONObject();

        JSONObject iq = new JSONObject();
        iq.put(IQ.ID, query.id());
        iq.put(IQ.TYPE, IQType.QUERY.toString());
        iq.put(IQ.METHOD, query.method());

        addContent(iq, query);

        root.put(Stanza.IQ, iq);
        return root;
    }

    private JSONObject encodeResult(IQResult result) {
        JSONObject root = new JSONObject();

        JSONObject iq = new JSONObject();
        iq.put(IQ.ID, result.id());
        iq.put(IQ.TYPE, IQType.RESULT.toString());
        iq.put(IQ.METHOD, result.method());

        addContent(iq, result);

        root.put(Stanza.IQ, iq);
        return root;
    }

    private JSONObject encodeError(IQError error) {
        JSONObject root = new JSONObject();

        JSONObject content = new JSONObject();
        content.put(IQError.STATUS, error.status());
        content.put(IQError.DESCRIPTION, error.description());

        JSONObject iq = new JSONObject();
        iq.put(IQ.ID, error.id());
        iq.put(IQ.TYPE, error.type().toString());
        iq.put(IQ.CONTENT, content);

        root.put(Stanza.IQ, iq);
        return root;
    }

    private void addContent(JSONObject object, IQQuery query) {
        IqCodec codec = iqCodecs.get(query.method());
        JSONObject content = (codec != null) ? codec.encode(query) : (JSONObject) query.content();

        if (content != null) {
            object.put(IQ.CONTENT, content);
        }
    }

    private void addContent(JSONObject object, IQResult result) {
        IqCodec codec = iqCodecs.get(result.method());
        JSONObject content = (codec != null) ? codec.encode(result) : (JSONObject) result.content();

        if (content != null) {
            object.put(IQ.CONTENT, content);
        }
    }
}