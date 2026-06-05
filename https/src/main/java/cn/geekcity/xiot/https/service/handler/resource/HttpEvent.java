package cn.geekcity.xiot.https.service.handler.resource;

import cn.geekcity.xiot.https.service.handler.HttpHandler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServerResponse;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;

public abstract class HttpEvent implements HttpHandler {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass().getSimpleName());

    private final String path;
    private Vertx vertx;

    public HttpEvent(String path) {
        this.path = path;
    }

    @Override
    public void initialize(Router router) {
        logger.info("=> GET " + path + " (SSE)");
        router.get(path).handler(this::handle);
    }

    private void handle(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        response.setChunked(true);
        response.putHeader("Content-Type", "text/event-stream");
        response.putHeader("Cache-Control", "no-cache");
        response.putHeader("Connection", "keep-alive");

        // 发送一个初始注释，可以省略
//        response.write(":ok\n\n");

        // 处理这个连接
        onConnectionEstablished(response);

        // 客户端断开连接时清理定时器
        response.closeHandler(x -> onConnectionClosed(response));
    }

    protected abstract void onConnectionEstablished(HttpServerResponse response);

    protected abstract void onConnectionClosed(HttpServerResponse response);
}
