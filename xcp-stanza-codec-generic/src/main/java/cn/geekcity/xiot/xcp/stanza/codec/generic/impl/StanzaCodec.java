package cn.geekcity.xiot.xcp.stanza.codec.generic.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.iq.*;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ouyang
 */
public class StanzaCodec {

    private final Map<String, IqCodec> iqCodecs = new HashMap<>();
    private final Map<String, MessageCodec> messageCodecs = new HashMap<>();

    public StanzaCodec() {
        StanzaCodecInitializer.init(this);
    }

    public Stanza decode(JSONObject object) {
        JSONObject iq = object.optJSONObject(Stanza.IQ);
        if (iq != null) {
            return decodeIQ(iq);
        }

        JSONObject message = object.optJSONObject(Stanza.MESSAGE);
        if (message != null) {
            return decodeMessage(message);
        }

        throw new IllegalArgumentException("invalid message: " + object);
    }

    public Map<String, IqCodec> IQCodecs(){
        return iqCodecs;
    }

    public Map<String, MessageCodec> MessageCodecs() {
        return messageCodecs;
    }

    private Message<? extends Notice> decodeMessage(JSONObject object) {
        String id = object.optString(Message.ID, "");
        String topic = object.optString(Message.TOPIC, "");
        String type = object.optString(Message.TYPE, "");
        JSONObject payload = object.optJSONObject(Message.PAYLOAD);

        MessageCodec codec = messageCodecs.get(topic);
        if (codec != null) {
            return codec.decode(id, type, payload);
        }

        throw new IllegalArgumentException("invalid message: " + object);
    }

    private IQ decodeIQ(JSONObject object) {
        String id = object.optString(IQ.ID, "");
        String type = object.optString(IQ.TYPE, "");
        String method = object.optString(IQ.METHOD, "");
        JSONObject content = object.optJSONObject(IQ.CONTENT);

        switch (IQType.from(type)) {
            case QUERY:
                return decodeQuery(id, method, content);

            case RESULT:
                return decodeResult(id, method, content);

            case ERROR:
                if (content != null) {
                    int status = content.optInt(IQError.STATUS, -1);
                    String description = content.getString(IQError.DESCRIPTION);
                    return new IQError(id, status, description);
                } else {
                    throw new IllegalArgumentException("IQError invalid: no content");
                }

            default:
                throw new IllegalArgumentException("IQType invalid: " + type);
        }
    }

    public IQQuery decodeQuery(String id, String method, JSONObject content) {
        IQQuery query;

        IqCodec codec = iqCodecs.get(method);
        if (codec != null) {
            query = codec.toQuery(id, content);
        } else {
            query = new IQQuery(id, method);
        }

        return query;
    }

    public IQResult decodeResult(String id, String method, JSONObject content) {
        IQResult result;

        IqCodec codec = iqCodecs.get(method);
        if (codec != null) {
            result = codec.toResult(id, content);
        } else {
            result = new IQResult(id, method);
        }

        return result;
    }

    public JSONObject encode(Stanza message) {
        if (message instanceof IQ) {
            return encode((IQ) message);
        }

        if (message instanceof Message) {
            return encode((Message<? extends Notice>) message);
        }

        throw new IllegalArgumentException("message invalid: " + message.getClass().getSimpleName());
    }

    private JSONObject encode(Message<? extends Notice> message) {
        MessageCodec codec = messageCodecs.get(message.topic());
        if (codec == null) {
            throw new IllegalArgumentException("message ns not support: " + message.topic());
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
        if (codec == null) {
            throw new IllegalArgumentException("IQQuery method not support: " + query.method());
        }

        JSONObject content = codec.encode(query);
        if (content != null) {
            object.put(IQ.CONTENT, content);
        }
    }

    private void addContent(JSONObject object, IQResult result) {
        IqCodec codec = iqCodecs.get(result.method());
        if (codec == null) {
            throw new IllegalArgumentException("IQResult method not support: " + result.method());
        }

        JSONObject content = codec.encode(result);

        if (content != null) {
            object.put(IQ.CONTENT, content);
        }
    }
}