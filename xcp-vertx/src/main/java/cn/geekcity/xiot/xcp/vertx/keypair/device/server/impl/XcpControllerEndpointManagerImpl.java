package cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.utils.trace.XRequestTrace;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpControllerEndpoint;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpControllerEndpointHandler;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpControllerEndpointManager;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpControllerType;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class XcpControllerEndpointManagerImpl implements XcpControllerEndpointManager {

    private static final String CONTENT_TYPE = "application/json; charset=utf-8";
    private static final Logger logger = LoggerFactory.getLogger(XcpControllerEndpointManagerImpl.class.getSimpleName());
    private final XcpControllerType type;
    private final StanzaCodec codec;
    private final Function<IQQuery, Future<IQ>> executor;
    private final Map<String, XcpControllerEndpoint> endpoints = new HashMap<>();
    private XcpControllerEndpointHandler next;

    public XcpControllerEndpointManagerImpl(
            XcpControllerType type,
            StanzaCodec codec,
            Function<IQQuery, Future<IQ>> executor
    ) {
        this.type = type;
        this.codec = codec;
        this.executor = executor;
    }

    @Override
    public Collection<XcpControllerEndpoint> getEndpoints() {
        return endpoints.values();
    }

    @Override
    public void handler(XcpControllerEndpointHandler handler) {
        this.next = handler;
    }

    @Override
    public void handleRequest(HttpServerRequest request) {
        XRequestTrace trace = new XRequestTrace(request.getHeader("request-id"));
        logger.info("[" + trace.id() + "] " + request.method().name() + " " + request.uri());
        if (request.uri().equals("/health")) {
            request.response().setStatusCode(200).end("OK");
            return;
        }

        if (type != XcpControllerType.HTTP) {
            request.response().setStatusCode(404).setStatusMessage("NOT FOUND").end();
            return;
        }

        if (!request.uri().equals("/operations")) {
            request.response().setStatusCode(404).setStatusMessage("NOT FOUND").end();
            return;
        }

        request.response().putHeader("request-id", trace.id());
        request.bodyHandler(buffer -> this.handleBuffer(request, buffer));
    }

    private void handleBuffer(HttpServerRequest request, Buffer buffer) {
        try {
            Stanza stanza = codec.decode(buffer.toJsonObject());

            switch (stanza.stanzaType()) {
                case IQ:
                    handleIQQuery(request, (IQQuery) stanza);
                    break;

                case MESSAGE:
                    handleMessage(request, (Message<? extends Notice>) stanza);
                    break;

                default:
                    request.response().setStatusCode(400).setStatusMessage("invalid stanza: " + buffer).end();
                    break;
            }

        } catch (DecodeException | IllegalArgumentException e) {
            logger.error(e.getMessage());
            String message = e.getMessage().trim();
            request.response().setStatusCode(400).setStatusMessage("invalid query:" + message.replaceAll("\n", "").replaceAll("\r", "")).end();
        } catch (Exception e){
            logger.error(e.getMessage());
            String message = e.getMessage().trim();
            request.response().setStatusCode(400).setStatusMessage("Exception:" + message.replaceAll("\n", "").replaceAll("\r", "")).end();
        }
    }

    private void handleIQQuery(HttpServerRequest request, IQQuery query) {
        executor.apply(query).onComplete(ar -> {
            if (ar.succeeded()) {
                IQ result = ar.result();
                JsonObject object = codec.encode(result);
                logger.info("[" + query.id() + "] " + 200 + " " + object.encode());
                request.response()
                        .putHeader("Content-Type", CONTENT_TYPE)
                        .setStatusCode(200)
                        .end(object.encode());
            } else {
                JsonObject object = new JsonObject();
                object.put("status", 500);
                object.put("description", ar.cause().toString());
                logger.error("[" + query.id() + "] " + 500 + " " + object.encode());
                request.response()
                        .putHeader("Content-Type", CONTENT_TYPE)
                        .setStatusCode(500)
                        .end(object.encode());
            }
        });
    }

    private void handleMessage(HttpServerRequest request, Message<? extends Notice> message) {
        this.post(message).onComplete(ar -> {
            if (ar.succeeded()) {
                JsonObject object = new JsonObject().put("msg", "ok");
                logger.info("[" + message.id() + "] " + 200 + " " + object.encode());
                request.response()
                        .putHeader("Content-Type", CONTENT_TYPE)
                        .setStatusCode(200)
                        .end(object.encode());
            } else {
                JsonObject object = new JsonObject();
                object.put("status", 500);
                object.put("description", ar.cause().toString());
                logger.info("[" + message.id() + "] " + 500 + " " + object.encode());
                request.response()
                        .putHeader("Content-Type", CONTENT_TYPE)
                        .setStatusCode(500)
                        .end(object.encode());
            }
        });
    }

    private Future<Void> post(Message<? extends Notice> message) {
        Promise<Void> promise = Promise.promise();

//        switch (OwnerNoticeType.fromString(message.type())) {
//            case OWNERSHIP_TAKEN:
//                handleOwnershipTaken((OwnerMessage) message).onComplete(promise);
//                break;
//
//            case OWNERSHIP_DISCLAIMED:
//                handleOwnershipDisclaimed((OwnerMessage) message).onComplete(promise);
//                break;
//
//            default:
//                promise.fail("message type not support: " + message.type());
//                break;
//        }

        return promise.future();
    }


    //    private Future<Void> handleOwnershipTaken(OwnerMessage message) {
//        OwnershipTaken o = (OwnershipTaken) message.payload();
//        this.send(o.did(), message);
//        return Future.succeededFuture();
//    }
//
//    private Future<Void> handleOwnershipDisclaimed(OwnerMessage message) {
//        OwnershipDisclaimed o = (OwnershipDisclaimed) message.payload();
//        this.send(o.did(), message);
//        return Future.succeededFuture();
//    }

    @Override
    public void onActive(XcpControllerEndpoint endpoint) {
        endpoints.put(endpoint.id(), endpoint);

        if (next != null) {
            next.onActive(endpoint);
        }
    }

    @Override
    public void onInactive(XcpControllerEndpoint endpoint) {
        endpoints.remove(endpoint.id());

        if (next != null) {
            next.onInactive(endpoint);
        }
    }
}
