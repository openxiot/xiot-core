package cn.geekcity.xiot.xcp.vertx.controller.server.example;

import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceEventOccurred;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.message.device.DeviceMessage;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerEndpoint;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerServer;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.UUID;

/**
 *  实现的效果：
 *  1. 注册query handler, 接收 client 的 iq query 请求;
 *  2. 每隔 10 秒钟向 client 广播一条 device notice message;
 *
 * @author malongbo
 */
public abstract class AbstractExample extends AbstractVerticle {
    private static final String TAG = "AbstractExample";
    protected final Logger logger = LoggerFactory.getLogger("example");

    protected XcpControllerServer server;
    protected long noticeSenderTimer = 0;

    @Override
    public void start(Promise<Void> startPromise) {
        server.addQueryHandler(GetProperties.METHOD, this::onGetProperties);

        server.listen(ar -> {
            if (ar.succeeded()) {
                logger.info(String.format("start server success, listen on port %d", server.actualPort()));
                this.noticeSenderTimer = this.vertx.setPeriodic(60 * 1000, id -> this.sendNotice());
                startPromise.complete();
            } else {
                logger.error("start server failure, cause: " + ar.cause().getMessage());
                startPromise.fail(ar.cause());
            }
        });
    }

    @Override
    public void stop(Promise<Void> stopPromise) throws Exception {
        this.server.close().onComplete(ar -> {
            if (ar.succeeded()) {
                logger.info("server stopped");
                if (this.noticeSenderTimer > 0) {
                    this.vertx.cancelTimer(this.noticeSenderTimer);
                }
                stopPromise.complete();
            } else {
                logger.error("server stop failure, cause: " + ar.cause().getMessage());
                stopPromise.fail(ar.cause());
            }
        });
    }

    /**
     * 处理 client 的 get properties query
     * @param endpoint endpoint
     * @param query iq query
     * @return result future
     */
    private Future<IQ> onGetProperties(XcpControllerEndpoint endpoint, IQQuery query) {
        GetProperties.Query q = (GetProperties.Query) query;
        return Future.succeededFuture(q.error(Status.QUERY_NOT_SUPPORTED, "未实现"));
    }

    /**
     * 发送一条通知消息
     */
    private void sendNotice() {
        this.server.send(new DeviceMessage(
                UUID.randomUUID().toString(),
                DeviceNoticeType.EVENT_OCCURRED,
                new DeviceEventOccurred(new EventOperation("eee.1.1"))
        ));
    }
}
