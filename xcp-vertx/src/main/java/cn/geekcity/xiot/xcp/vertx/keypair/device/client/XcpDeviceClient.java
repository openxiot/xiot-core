package cn.geekcity.xiot.xcp.vertx.keypair.device.client;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.impl.mqtt.XcpDeviceClientMqttImpl;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.impl.ws.XcpDeviceClientWsImpl;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.net.ClientOptionsBase;
import io.vertx.mqtt.MqttClientOptions;

public interface XcpDeviceClient {

    static XcpDeviceClient createWs(
            String id,
            Vertx vertx,
            String productId,
            String serialNumber,
            String deviceType,
            XcpDeviceClientCipher cipher,
            XcpFrameCodecType codec
    ) {
        return createWs(id, vertx, new HttpClientOptions(), productId, serialNumber, deviceType, cipher, codec);
    }

    static XcpDeviceClient createWs(
            String id,
            Vertx vertx,
            HttpClientOptions options,
            String productId,
            String serialNumber,
            String deviceType,
            XcpDeviceClientCipher cipher,
            XcpFrameCodecType codec
    ) {
        return new XcpDeviceClientWsImpl(id, vertx, options, productId, serialNumber, deviceType, cipher, codec);
    }

    static XcpDeviceClient createMqtt(
            String id,
            Vertx vertx,
            MqttClientOptions options,
            String productId,
            String serialNumber,
            String deviceType,
            XcpDeviceClientCipher cipher,
            XcpFrameCodecType codec
    ) {
        return new XcpDeviceClientMqttImpl(id, vertx, options, productId, serialNumber, deviceType, cipher, codec);
    }

    /**
     * set Http options
     * @param options options
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient options(ClientOptionsBase options);

    /**
     * set Client cipher
     * @param cipher cipher
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient cipher(XcpDeviceClientCipher cipher);

    /**
     * Connects to an XCP server calling connectHandler after connection
     *
     * @param host  hostname/ip address of the XCP server
     * @param port  port of the XCP server
     * @param verifiedHandler  handler called when the asynchronous verify call ends
     * @return  current XCP client instance
     */
    @Fluent
    XcpDeviceClient connect(String host, int port, Handler<AsyncResult<IQ>> verifiedHandler);

    /**
     * Disconnects valueOf the XCP server
     *
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient disconnect();

    /**
     * Disconnects valueOf the XCP server calling disconnectHandler after disconnection
     *
     * @param disconnectHandler handler called when asynchronous disconnect call ends
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient disconnect(Handler<AsyncResult<Void>> disconnectHandler);
    
    /**
     * Set a handler that will be called when the connection with server is closed
     *
     * @param closeHandler handler to call
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient closeHandler(Handler<Void> closeHandler);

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
    XcpDeviceClient exceptionHandler(Handler<Throwable> handler);

    /**
     * Set a handler that will be called when the query received
     *
     * @param method method of query
     * @param handler handler to call
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient addQueryHandler(String method, Handler<IQQuery> handler);

    /**
     * Set a handler that will be called when the query received
     *
     * @param topic topic of message
     * @param handler handler to call
     * @return current XCP Device client instance
     */
    @Fluent
    XcpDeviceClient addMessageHandler(String topic, Handler<Message<? extends Notice>> handler);

    /**
     * Send a query and handler will be called when the response for query received
     *
     * @param query query to send
     * @param handler result handler to call
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient send(IQQuery query, Handler<AsyncResult<IQ>> handler);

    /**
     * Send a query and handler will be called when the response for query received
     *
     * @param query query to send
     * @param handler result handler to call
     * @param timeoutMS timeout
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeoutMS);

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
    XcpDeviceClient send(IQResult result);

    /**
     * Send an error
     *
     * @param error error to send
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient send(IQError error);

    /**
     * Send a message
     *
     * @param message message to send
     * @return current XCP client instance
     */
    @Fluent
    XcpDeviceClient send(Message<? extends Notice> message);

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

    /**
     * set Xcp Binary Frame Codec
     * @param codec frame binary codec
     */
    void frameCodec(XcpBinaryCodec codec);
}