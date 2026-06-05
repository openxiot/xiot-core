package cn.geekcity.xiot.xcp.vertx.ssl.device.client;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.ssl.device.client.impl.mqtt.vertx.XcpsDeviceClientMqttImpl;
import cn.geekcity.xiot.xcp.vertx.ssl.device.client.impl.mqtt.paho.XcpsDeviceClientPahoImpl;
import cn.geekcity.xiot.xcp.vertx.ssl.device.client.impl.ws.XcpsDeviceClientWsImpl;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.mqtt.MqttClientOptions;

import javax.net.ssl.SSLSocketFactory;

public interface XcpsDeviceClient {

    static XcpsDeviceClient createWs(
            Vertx vertx,
            HttpClientOptions options,
            String did,
            String deviceType
    ) {
        return new XcpsDeviceClientWsImpl(vertx, options, did, deviceType);
    }

    static XcpsDeviceClient createWs(
            Vertx vertx,
            HttpClientOptions options,
            String did,
            DeviceType type
    ) {
        return new XcpsDeviceClientWsImpl(vertx, options, did, type.toString());
    }

    static XcpsDeviceClient createMqtt(
            Vertx vertx,
            MqttClientOptions options,
            String did,
            String deviceType
    ) {
        return new XcpsDeviceClientMqttImpl(vertx, options, did, deviceType);
    }

    static XcpsDeviceClient createMqtt(
            Vertx vertx,
            SSLSocketFactory factory,
            String did,
            String deviceType
    ) {
        return new XcpsDeviceClientPahoImpl(vertx, factory, did, deviceType);
    }

    /**
     * Connects to an XCP server calling connectHandler after connection
     *
     * @param host  hostname/ip address of the XCP server
     * @param port  port of the XCP server
     * @param connectHandler connection handler
     * @return  current XCP client instance
     */
    @Fluent
    XcpsDeviceClient connect(String host, int port, Handler<AsyncResult<Void>> connectHandler);

    /**
     * Disconnects valueOf the XCP server
     *
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient disconnect();

    /**
     * Disconnects valueOf the XCP server calling disconnectHandler after disconnection
     *
     * @param disconnectHandler handler called when asynchronous disconnect call ends
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient disconnect(Handler<AsyncResult<Void>> disconnectHandler);
    
    /**
     * Set a handler that will be called when the connection with server is closed
     *
     * @param closeHandler handler to call
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient closeHandler(Handler<Void> closeHandler);

    /**
     * Set an exception handler for the client, that will be called when an error happens
     * in internal netty structures.
     *
     * {@code io.netty.handler.codec.DecoderException} can be one of the cause
     *
     * @param handler the exception handler
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient exceptionHandler(Handler<Throwable> handler);

    /**
     * Set a handler that will be called when the query received
     *
     * @param method method of query
     * @param handler handler to call
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient addQueryHandler(String method, Handler<IQQuery> handler);

    /**
     * Set a handler that will be called when the query received
     *
     * @param topic topic of message
     * @param handler handler to call
     * @return current XCP Device client instance
     */
    @Fluent
    XcpsDeviceClient addMessageHandler(String topic, Handler<Message<? extends Notice>> handler);

    /**
     * Send a query and handler will be called when the response for query received
     *
     * @param query query to send
     * @param handler result handler to call
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient send(IQQuery query, Handler<AsyncResult<IQ>> handler);

    /**
     * Send a query and handler will be called when the response for query received
     *
     * @param query query to send
     * @param handler result handler to call
     * @param timeoutMS timeout
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeoutMS);

    /**
     * Send a query
     *
     * @param query query to send
     * @return future of response
     */
    Future<IQ> send(IQQuery query);

    /**
     * Send a result
     *
     * @param result result to send
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient send(IQResult result);

    /**
     * Send an error
     *
     * @param error error to send
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient send(IQError error);

    /**
     * Send a message
     *
     * @param message message to send
     * @return current XCP client instance
     */
    @Fluent
    XcpsDeviceClient send(Message<? extends Notice> message);

    /**
     * get next id for message
     *
     * @return next id
     */
    String nextStanzaId();

    /**
     * get device id
     *
     * @return current device identifier for the XCP client instance
     */
    String did();

    /**
     * get device type
     *
     * @return current device type for the XCP client instance
     */
    String type();

    /**
     * get connection status
     *
     * @return connected or not connect
     */
    boolean connected();
}