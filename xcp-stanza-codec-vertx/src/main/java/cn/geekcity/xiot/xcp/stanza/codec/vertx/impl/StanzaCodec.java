package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.iq.*;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import io.vertx.core.json.JsonObject;

import java.util.HashMap;
import java.util.Map;

public class StanzaCodec {

    private static StanzaCodec INSTANCE;
    private static final Object OBJECT = new Object();

    public static StanzaCodec getInstance() {
        synchronized (OBJECT) {
            if (INSTANCE == null) {
                INSTANCE = new StanzaCodec();
            }

            return INSTANCE;
        }
    }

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

    public Stanza decode(JsonObject object) {
        JsonObject iq = object.getJsonObject(Stanza.IQ, null);
        if (iq != null) {
            return decodeIQ(iq);
        }

        JsonObject message = object.getJsonObject(Stanza.MESSAGE, null);
        if (message != null) {
            return decodeMessage(message);
        }

        throw new IllegalArgumentException("invalid stanza: " + object);
    }

    private Message<? extends Notice> decodeMessage(JsonObject object) {
        String id = object.getString(Message.ID, "");
        String topic = object.getString(Message.TOPIC, "");
        String type = object.getString(Message.TYPE, "");
        JsonObject payload = object.getJsonObject(Message.PAYLOAD, null);

        MessageCodec codec = messageCodecs.get(topic);
        if (codec != null) {
            return codec.decode(id, type, payload);
        }

        throw new IllegalArgumentException("invalid message: " + topic);
    }

    private IQ decodeIQ(JsonObject object) {
        String id = object.getString(IQ.ID, "");
        String type = object.getString(IQ.TYPE, "");
        String method = object.getString(IQ.METHOD, "");
        JsonObject content = object.getJsonObject(IQ.CONTENT, null);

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

    public IQ decodeQuery(String id, String method, JsonObject content) {
        IQQuery query;

        IqCodec codec = iqCodecs.get(method);
        if (codec != null) {
            query = codec.toQuery(id, content);
        } else {
            query = new IQQuery(id, method, content);
        }

        return query;
    }

    public IQ decodeResult(String id, String method, JsonObject content) {
        IQResult result;

        IqCodec codec = iqCodecs.get(method);
        if (codec != null) {
            result = codec.toResult(id, content);
        } else {
            result = new IQResult(id, method, content);
        }

        return result;
    }

    public JsonObject encode(Stanza stanza) {
        if (stanza instanceof IQ) {
            return encode((IQ) stanza);
        }

        if (stanza instanceof Message) {
            return encode((Message<? extends Notice>) stanza);
        }

        throw new IllegalArgumentException("stanza invalid: " + stanza.getClass().getSimpleName());
    }

    private JsonObject encode(Message<? extends Notice> message) {
        MessageCodec codec = messageCodecs.get(message.topic());
        if (codec == null) {
            throw new IllegalArgumentException("MessageCodec not found: " + message.topic());
        }

        JsonObject object = new JsonObject();
        object.put(Message.ID, message.id());
        object.put(Message.TOPIC, message.topic());
        object.put(Message.TYPE, message.type());

        JsonObject payload = codec.encode(message);
        if (payload != null) {
            object.put(Message.PAYLOAD, payload);
        }

        JsonObject root = new JsonObject();
        root.put(Stanza.MESSAGE, object);
        return root;
    }

    private JsonObject encode(IQ iq) {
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

    private JsonObject encodeQuery(IQQuery query) {
        JsonObject root = new JsonObject();

        JsonObject iq = new JsonObject();
        iq.put(IQ.ID, query.id());
        iq.put(IQ.TYPE, IQType.QUERY.toString());
        iq.put(IQ.METHOD, query.method());

        addContent(iq, query);

        root.put(Stanza.IQ, iq);
        return root;
    }

    private JsonObject encodeResult(IQResult result) {
        JsonObject root = new JsonObject();

        JsonObject iq = new JsonObject();
        iq.put(IQ.ID, result.id());
        iq.put(IQ.TYPE, IQType.RESULT.toString());
        iq.put(IQ.METHOD, result.method());

        addContent(iq, result);

        root.put(Stanza.IQ, iq);
        return root;
    }

    private JsonObject encodeError(IQError error) {
        JsonObject root = new JsonObject();

        JsonObject content = new JsonObject();
        content.put(IQError.STATUS, error.status());
        content.put(IQError.DESCRIPTION, error.description());

        JsonObject iq = new JsonObject();
        iq.put(IQ.ID, error.id());
        iq.put(IQ.TYPE, error.type().toString());
        iq.put(IQ.CONTENT, content);

        root.put(Stanza.IQ, iq);
        return root;
    }

    private void addContent(JsonObject object, IQQuery query) {
        IqCodec codec = iqCodecs.get(query.method());
        JsonObject content = (codec != null) ? codec.encode(query) : (JsonObject) query.content();

        if (content != null) {
            object.put(IQ.CONTENT, content);
        }
    }

    private void addContent(JsonObject object, IQResult result) {
        IqCodec codec = iqCodecs.get(result.method());
        JsonObject content = (codec != null) ? codec.encode(result) : (JsonObject) result.content();

        if (content != null) {
            object.put(IQ.CONTENT, content);
        }
    }
}