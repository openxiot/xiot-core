package cn.geekcity.xiot.xcp.vertx.ssl.device.server;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.xcp.vertx.common.device.server.*;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.ssl.device.server.impl.mqtt.XcpsDeviceServerMqttImpl;
import cn.geekcity.xiot.xcp.vertx.ssl.device.server.impl.ws.XcpsDeviceServerWsImpl;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.mqtt.MqttServerOptions;

import java.util.Collection;
import java.util.List;

public interface XcpsDeviceServer {

    /**
     * Return a XCP server instance
     *
     * @param vertx Vert.x instance
     * @param options Http server options (contains server cert and trust cert)
     * @param accessKey XCP Device AccessKey
     * @param ownership XCP Ownership
     * @param factory the device instance factory
     * @return XCP server instance
     */
    static XcpsDeviceServer createWs(
            Vertx vertx,
            HttpServerOptions options,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            XcpDeviceFactory factory
    ) {
        return new XcpsDeviceServerWsImpl(vertx, options, accessKey, ownership, factory);
    }

    /**
     * 创建一个Mqtt类型的XcpDeviceServer实例。
     *
     * @param vertx Vertx实例
     * @param options MQTT服务器选项
     * @param accessKey XCP访问密钥
     * @param ownership XCP Ownership
     * @param factory XCP设备工厂
     * @return XcpDeviceServer实例
     */
    static XcpsDeviceServer createMqtt(
            Vertx vertx,
            MqttServerOptions options,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            XcpDeviceFactory factory
    ) {
        return new XcpsDeviceServerMqttImpl(vertx, options, accessKey, ownership, factory);
    }


    /**
     * Start the server listening for incoming connections using the specified options
     * through the constructor
     *
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpsDeviceServer listen();

    /**
     * Start the server listening for incoming connections on the port specified but on
     * "0.0.0.0" as host. It ignores any options specified through the constructor
     *
     * @param port the port to listen on
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpsDeviceServer listen(int port);

    /**
     * Start the server listening for incoming connections on the port and host specified
     *
     * @param port the port to listen on
     * @param host the host to listen on
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpsDeviceServer listen(int port, String host);

    /**
     * Start the server listening for incoming connections using the specified options
     * through the constructor
     *
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpsDeviceServer listen(Handler<AsyncResult<XcpsDeviceServer>> listenHandler);

    /**
     * Start the server listening for incoming connections on the port specified but on
     * "0.0.0.0" as host. It ignores any options specified through the constructor
     *
     * @param port          the port to listen on
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpsDeviceServer listen(int port, Handler<AsyncResult<XcpsDeviceServer>> listenHandler);

    /**
     * Start the server listening for incoming connections on the port and host specified
     * It ignores any options specified through the constructor
     *
     * @param port          the port to listen on
     * @param host          the host to listen on
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpsDeviceServer listen(int port, String host, Handler<AsyncResult<XcpsDeviceServer>> listenHandler);

    /**
     * The actual port the server is listening on. This is useful if you bound the server specifying 0 as port number
     * signifying an ephemeral port
     *
     * @return the actual port the server is listening on.
     */
    int actualPort();

    /**
     * Close the server.
     * <p>
     * The close happens asynchronously and the server may not be closed until some time after the call has returned.
     *
     * @return a reference to this, so the API can be used fluently
     */
    Future<Void> close();

    /**
     * Set endpoint handler for device
     *
     * @param handler the handler called on a device endpoint connected
     * @return a reference to this, so the API can be used fluently
     */
    XcpsDeviceServer deviceEndpointHandler(XcpDeviceEndpointHandler handler);

    /**
     * Close the server supplying a handler that will be called when the server is actually closed (or has failed).
     *
     * @param completionHandler the handler called on completion
     */
    void close(Handler<AsyncResult<Void>> completionHandler);

    /**
     * send the query that will be called when the server is actually invoked (or has failed).
     *
     * @param query the query invocation
     * @return the result for query
     */
    Future<IQ> execute(IQQuery query);

    /**
     * send a message to device
     *
     * @param did the device id
     * @param message the message
     */
    void send(String did, Message<? extends Notice> message);

    /**
     * get Device Endpoints
     *
     * @return all endpoints
     */
    Collection<XcpDeviceEndpoint> deviceEndpoints();

    /**
     * 获取设备影子
     *
     * @param did 设备ID
     * @return 设备影子
     */
    List<Shadow> getShadow(String did);
}