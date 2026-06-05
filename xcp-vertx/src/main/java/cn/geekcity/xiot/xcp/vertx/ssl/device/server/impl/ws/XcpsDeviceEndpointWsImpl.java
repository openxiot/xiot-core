package cn.geekcity.xiot.xcp.vertx.ssl.device.server.impl.ws;

import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.vertx.common.device.DeviceAccessProtocol;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpAccessKey;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceEndpointHandler;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceFactory;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpOwnership;
import cn.geekcity.xiot.xcp.vertx.ssl.device.server.impl.XcpsDeviceEndpoint;
import io.vertx.core.Vertx;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.http.WebSocketFrame;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.SocketAddress;

/**
 * @author ouyang
 */
public class XcpsDeviceEndpointWsImpl extends XcpsDeviceEndpoint {

    private final ServerWebSocket socket;

    public XcpsDeviceEndpointWsImpl(
            Vertx vertx,
            ServerWebSocket socket,
            DeviceImage root,
            XcpDeviceFactory factory,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            StanzaCodec stanzaCodec,
            XcpDeviceEndpointHandler handler
    ) {
        super(vertx, root, factory, accessKey, ownership, stanzaCodec, handler);

        this.socket = socket;
        this.socket.endHandler(this::onEnd);
        this.socket.closeHandler(this::onClose);
        this.socket.exceptionHandler(this::onException);
        this.socket.frameHandler(this::onRecv);

        doActive()
                .map(x -> doOnline())
                .compose(this::postActive)
                .onSuccess(x -> {
                    logger.info("active succeeded, did: " + x.did());
                })
                .onFailure(e -> {
                    e.printStackTrace();
                    logger.info("active failed: " + e.getMessage());
                    socket.close();
                    this.cleanup();
                });
    }

    @Override
    public void close() {
        this.socket.close();
        this.cleanup();
    }

    @Override
    public boolean connected() {
        return (! this.socket.isClosed());
    }

    @Override
    public String protocol() {
        return DeviceAccessProtocol.XCP_OVER_WEBSOCKETS;
    }

    @Override
    public SocketAddress localAddress() {
        return socket.localAddress();
    }

    @Override
    public SocketAddress remoteAddress() {
        return socket.remoteAddress();
    }

    private void onRecv(WebSocketFrame frame) {
        try {
            if (frame.isText()) {
                logger.info("recv: " + frame.textData());
                JsonObject o = new JsonObject(frame.textData());
                handleStanza(stanzaCodec.decode(o));
            }
        } catch (Exception e) {
            if (e instanceof DecodeException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid json: " + e.getMessage()));
            }  else {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid message: " + e.getMessage()));
            }
        }
    }

    @Override
    public void write(Stanza stanza) {
        JsonObject o = stanzaCodec.encode(stanza);
        String text = o.encode();

        try {
            logger.info("send: " + text);
            this.socket.writeFinalTextFrame(text);
        } catch (Exception e) {
            logger.error("write failed, exception: " + e);
        }
    }
}