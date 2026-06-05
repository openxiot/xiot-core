package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.ws;

import cn.geekcity.xiot.spec.codec.vertx.device.DeviceCodec;
import cn.geekcity.xiot.spec.codec.vertx.operation.ActionOperationCodec;
import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.codec.vertx.shadow.DeviceShadowCodec;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Hello;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerEndpoint;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerServer;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.AbstractXcpControllerServer;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.XcpControllerHandler;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpHeaders;
import io.vertx.core.http.HttpMethod;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.http.impl.ServerWebSocketImpl;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonArray;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.CorsHandler;
import io.vertx.ext.web.handler.StaticHandler;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

/**
 * WebSocket 端 Controller Server 实现.
 *
 * @author malongbo
 */
public class XcpControllerServerWsImpl extends AbstractXcpControllerServer {

    private static final Logger logger = LoggerFactory.getLogger(XcpControllerServerWsImpl.class .getSimpleName());
    private static final String URI_HEALTH = "/v1/health";
    private static final String URI_ROOT = "/v1/root";
    private static final String URI_DEVICES = "/v1/devices";
    private static final String URI_DEVICE = "/v1/device";
    private static final String URI_SHADOWS = "/v1/shadows";
    private static final String URI_SHADOW = "/v1/shadow";
    private static final String URI_INSTANCE = "/v1/instance";
    private static final String URI_PROPERTIES = "/v1/properties";
    private static final String URI_ACTIONS = "/v1/actions";
    private static final String URI_WEBUI = "/*";
    private final HttpServer server;
    private final String webui;
    private final XcpControllerServerWsOptions options;
    private final XcpControllerHandler handler;
    private final BiFunction<String, String, Future<String>> authorize;

    public XcpControllerServerWsImpl(
            Vertx vertx,
            String webui,
            XcpControllerServerWsOptions options,
            StanzaCodec codec,
            XcpControllerHandler handler,
            BiFunction<String, String, Future<String>> authorize
    ) {
        super(logger, vertx, codec);

        this.webui = webui;
        this.options = options == null ? new XcpControllerServerWsOptions() : options;
        this.server = vertx.createHttpServer(options);
        this.handler = handler;
        this.authorize = authorize;

        this.addQueryHandler(Hello.METHOD, this::onHello);
        this.addQueryHandler(Ping.METHOD, this::onPing);
        this.addQueryHandler(Byebye.METHOD, this::onByebye);
    }

    @Override
    public XcpControllerServer listen(Handler<AsyncResult<XcpControllerServer>> listenHandler) {
        if (webui != null) {
            server.requestHandler(createRouter(URI_WEBUI, webui));
        }

        server.webSocketHandler(this::handleWebsocket);
        server.exceptionHandler(this::onException);

        server.listen(options.getPort(), options.getHost(), ar -> {
            if (ar.succeeded()) {
                logger.debug(String.format("server listened on %s:%d, and keepalive timeout is %d seconds", options.getHost(), options.getPort(), options.getKeepAliveTimeout()));
            } else {
                logger.error(String.format("server listen on %s:%d failure, cause: %s", options.getHost(), options.getPort(), ar.cause().getMessage()));
            }
            if (listenHandler != null) {
                listenHandler.handle(ar.map(this));
            }
        });

        return this;
    }

    @Override
    public XcpControllerServer listen(int port, Handler<AsyncResult<XcpControllerServer>> listenHandler) {
        options.setPort(port);
        return this.listen(listenHandler);
    }

    @Override
    public XcpControllerServer listen(String host, int port, Handler<AsyncResult<XcpControllerServer>> listenHandler) {
        options.setHost(host);
        options.setPort(port);
        return this.listen(listenHandler);
    }

    @Override
    public int actualPort() {
        return server.actualPort();
    }

    @Override
    public Future<Void> close() {
        return this.server.close();
    }

    private Router createRouter(String path, String webui) {
        Router router = Router.router(vertx);

        if (handler != null) {
            router.route().handler(BodyHandler.create());
            router.get(URI_HEALTH).handler(this::getHealth);
            router.get(URI_ROOT).handler(this::getRoot);
            router.get(URI_DEVICES).handler(this::getDevices);
            router.get(URI_DEVICE).handler(this::getDevice);
            router.get(URI_SHADOWS).handler(this::getShadows);
            router.get(URI_SHADOW).handler(this::getShadow);
            router.get(URI_INSTANCE).handler(this::getInstance);
            router.get(URI_PROPERTIES).handler(this::getProperties);
            router.put(URI_PROPERTIES).handler(this::setProperties);
            router.put(URI_ACTIONS).handler(this::invokeActions);
        }

        router.get(path).handler(StaticHandler.create(webui));

        enableCORS(router);

        return router;
    }

    private void enableCORS(Router router) {
        Set<String> allowedHeaders = new HashSet<>();
        allowedHeaders.add("x-requested-with");
        allowedHeaders.add("Access-Control-Allow-Origin");
        allowedHeaders.add("origin");
        allowedHeaders.add("Content-Type");
        allowedHeaders.add("accept");

        Set<HttpMethod> allowedMethods = new HashSet<>();
        allowedMethods.add(HttpMethod.GET);
        allowedMethods.add(HttpMethod.PUT);
        allowedMethods.add(HttpMethod.POST);
        allowedMethods.add(HttpMethod.OPTIONS);
        allowedMethods.add(HttpMethod.DELETE);
        allowedMethods.add(HttpMethod.PATCH);

        router.route().handler(CorsHandler.create().addOrigin("*").allowedHeaders(allowedHeaders).allowedMethods(allowedMethods));
    }

    private void getHealth(RoutingContext ctx) {
        try {
            handler.getHealth()
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void getRoot(RoutingContext ctx) {
        try {
            logger.info("getRoot");
            handler.getRoot()
                    .map(DeviceCodec::encode)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void getDevices(RoutingContext ctx) {
        try {
            logger.info("getDevices");
            handler.getDevices()
                    .map(DeviceCodec::encode)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void getDevice(RoutingContext ctx) {
        try {
            String did = ctx.request().getParam("did");
            logger.info("getDevice: " + did);
            handler.getDevice(did)
                    .map(DeviceCodec::encode)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void getShadows(RoutingContext ctx) {
        try {
            String did = ctx.request().getParam("did");
            String[] deviceIds = did.split(",");
            logger.info("getShadows: " + did);
            handler.getShadows(Arrays.asList(deviceIds))
                    .map(DeviceShadowCodec::encode)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void getShadow(RoutingContext ctx) {
        try {
            String did = ctx.request().getParam("did");
            logger.info("getShadow: " + did);
            handler.getShadow(did)
                    .map(DeviceShadowCodec::encode)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void getInstance(RoutingContext ctx) {
        try {
            String type = ctx.request().getParam("type");
            logger.info("getInstance: " + type);
            handler.getInstance(type)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void getProperties(RoutingContext ctx) {
        try {
            String pid = ctx.request().getParam("pid");
            logger.info("setProperties: " + pid);
            List<String> properties = Arrays.asList(pid.split(","));
            List<PropertyOperation> list = properties.stream().map(PropertyOperation::new).collect(Collectors.toList());
            handler.getProperties(list)
                    .map(PropertyOperationCodec.Get.RESULT::encode)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void setProperties(RoutingContext ctx) {
        try {
            JsonArray array = ctx.body().asJsonArray();
            logger.info("setProperties: " + array);
            List<PropertyOperation> list = PropertyOperationCodec.Set.QUERY.decode(array);
            handler.setProperties(list)
                    .map(PropertyOperationCodec.Set.RESULT::encode)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

    private void invokeActions(RoutingContext ctx) {
        try {
            JsonArray array = ctx.body().asJsonArray();
            logger.info("invokeActions: " + array);
            List<ActionOperation> list = ActionOperationCodec.QUERY.decode(array);
            handler.invokeActions(list)
                    .map(ActionOperationCodec.RESULT::encode)
                    .onSuccess(x -> ctx.response().end(x.toBuffer()))
                    .onFailure(e -> ctx.response().setStatusCode(500).end(e.getMessage()));
        } catch (Exception e) {
            ctx.response().setStatusCode(500).end(e.getMessage());
        }
    }

//    private Router createRouter()
//        router.route().handler(ctx -> {
//            // print access log
//            HttpServerRequest req = ctx.request();
//            HttpServerResponse resp = ctx.response();
//            XRequestTrace trace = new XRequestTrace(req.getHeader("x-request-id"));
//            ctx.response().putHeader("x-request-id", trace.id());
//            long startMs = System.currentTimeMillis();
//
//            ctx.next();
//
//            long finishMs = System.currentTimeMillis();
//            logger.info(String.format("%s %s %s %dms %d %s",
//                    req.method().name(), req.uri(), trace.id(), finishMs-startMs,
//                    resp.getStatusCode(), resp.getStatusMessage()));
//        });
//        router.get("/health").respond(ctx -> ctx.end("ok"));
//        router.get("/favicon.ico").respond(ctx -> ctx.response().setStatusCode(404).end());
//        // process all request
//        router.route().handler(ctx -> ctx.request().bodyHandler(buffer -> this.handleRequest(ctx, buffer)));
//        return router;
//    }

    private void handleWebsocket(ServerWebSocket so) {
        logger.info(String.format("handle a websocket connection, path: %s, remote address: %s",
                so.path(), so.remoteAddress().toString()));

        if (!so.path().equals(options.getWebsocketUri())) {
            so.reject();
            logger.info(String.format("%s wants to build a websocket connection with %s, but the path is not %s, reject!",
                    so.remoteAddress().toString(), so.path(), options.getWebsocketUri()));
        }

        if (authorize != null) {
            String requestId = so.headers().get("request-id");
            String token = getToken(so.headers().get(HttpHeaders.AUTHORIZATION));

            authorize.apply(requestId, token)
                    .onSuccess(userId -> {
                        logger.info("authorize success, id: " + userId);
                        handleAuthorizedWebsocket(so, userId);
                    })
                    .onFailure(e -> {
                        logger.info("authorize failure, token: " + token);
                        so.reject();
                    });
        } else {
            handleAuthorizedWebsocket(so, "null");
        }
    }

    private void handleAuthorizedWebsocket(ServerWebSocket so, String userId) {
        ServerWebSocketImpl serverSocket = (ServerWebSocketImpl) so;
        initKeepAlive(serverSocket.channelHandlerContext().pipeline(), options.getKeepAliveTimeout());

        XcpControllerEndpoint endpoint = new XcpControllerEndpointWsImpl(vertx, serverSocket, stanzaCodec, userId);
        endpoint.closeHandler(this::onClose)
                .exceptionHandler(this::onException)
                .inactiveHandler(this::onInactive)
                .queryHandler(this::handleQuery);

        this.onActive(endpoint);
    }

    protected String getToken(String authorization) {
        if (authorization == null) {
            return null;
        } else {
            String[] a = authorization.split(" ");
            if (a.length != 2) {
                return null;
            } else {
                String bearer = a[0];
                return !"Bearer".equalsIgnoreCase(bearer) ? null : a[1];
            }
        }
    }

//    private void handleRequest(RoutingContext ctx, Buffer buffer) {
//        try {
//            Stanza stanza = stanzaCodec.decode(buffer.toJsonObject());
//
//            if (stanza instanceof IQ) {
//                IQ iq = (IQ) stanza;
//                if (iq.type() == IQType.QUERY) {
//                    IQQuery query = (IQQuery)iq;
//                    this.handleQuery(query).onComplete(ar -> {
//                        if (ar.succeeded()) {
//                            ctx.json(stanzaCodec.encode(ar.result()));
//                        } else {
//                            ctx.json(query.error(Status.INTERNAL_ERROR, ar.cause().getMessage()));
//                        }
//                    });
//                } else {
//                    logger.info(String.format("received unsupported iq: %s, from: %s, over http",
//                            iq.type().toString(), ctx.request().remoteAddress().toString()));
//                    ctx.response().setStatusCode(400).setStatusMessage("unsupported iq type: " + iq.type()).end();
//                }
//            } else if (stanza instanceof Message) {
//                logger.info("received message not supported");
//                ctx.response().setStatusCode(400).setStatusMessage("unsupported iq message type").end();
//            }
//        } catch (Exception e){
//            String message = e.getMessage().trim();
//            message = message.replaceAll("\n", "").replaceAll("\r", "");
//            logger.error(message);
//            ctx.response()
//                    .setStatusCode(500)
//                    .setStatusMessage("Exception:" + message)
//                    .end();
//        }
//    }
}
