package cn.geekcity.xiot.xcp.netty.device.server.impl.ws;

import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncBiHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.netty.device.server.*;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetDevices;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
@ChannelHandler.Sharable
public class XcpServerWsHandler extends SimpleChannelInboundHandler<Object> implements XcpExecutor {

    private final Map<String, XcpEndpoint> endpoints = new HashMap<>();
    private final Map<String, String> devices = new HashMap<>();
    private final XcpDeviceFactory factory;
    private final XcpServerCipher cipher;
    private final StanzaCodec codec;
    private final String id;
    private final XcpEndpointHandler handler;

    /**
     * construct server handler
     * @param id id
     * @param factory device factory
     * @param cipher server cipher
     * @param handler endpoint handler
     */
    public XcpServerWsHandler(String id,
                              XcpDeviceFactory factory,
                              XcpServerCipher cipher,
                              XcpEndpointHandler handler) {
        if (id == null) {
            throw new IllegalArgumentException("id is null");
        }

        if (cipher == null) {
            throw new IllegalArgumentException("cipher is null");
        }

        if (factory == null) {
            throw new IllegalArgumentException("factory is null");
        }

        if (handler == null) {
            throw new IllegalArgumentException("endpoint handler is null");
        }

        this.id = id;
        this.factory = factory;
        this.cipher = cipher;
        this.handler = handler;
        this.codec = new StanzaCodec();
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        System.out.println("channelActive: channelId(long) => " + ctx.channel().id().asLongText());
        endpoints.put(ctx.channel().id().asLongText(), newEndpoint(ctx));
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        System.out.println("channelInactive: channelId(long) => " + ctx.channel().id().asLongText());
        endpoints.remove(ctx.channel().id().asLongText());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) {
        if (msg instanceof WebSocketFrame) {
            XcpEndpoint endpoint = endpoints.get(ctx.channel().id().asLongText());
            endpoint.onRecv((WebSocketFrame) msg);
        } else {
            System.out.println("channelRead0: " + msg.getClass().getSimpleName());
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        ctx.close();
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent e = (IdleStateEvent) evt;
            if (e.state() == IdleState.ALL_IDLE) {
                ctx.close();
            }
        }
    }

    @Override
    public void execute(IQQuery query, XcpCompletedHandler<IQResult> handler) {
        System.out.println("execute: " + query.id());

        if (query instanceof GetDevices.Query) {
            onGetDevices((GetDevices.Query) query, handler);
            return;
        }
//
//        if (query instanceof Kickoff.Query) {
//            onDeleteDevices((Kickoff.Query) query, handler);
//            return;
//        }

        if (query instanceof GetProperties.Query) {
            onGetProperties((GetProperties.Query) query, handler);
            return;
        }

        if (query instanceof SetProperties.Query) {
            onSetProperties((SetProperties.Query) query, handler);
            return;
        }

        if (query instanceof InvokeActions.Query) {
            onInvokeActions((InvokeActions.Query) query, handler);
            return;
        }

        handler.onFailed(new IotError(Status.ACTION_NOT_FOUND, "not supported"));
    }

    private XcpEndpoint newEndpoint(ChannelHandlerContext ctx) {
        return new XcpEndpointWsImpl(ctx, factory, cipher, codec)
                .activeHandler(new XcpAsyncHandler<XcpEndpoint>() {
                    @Override
                    public void handle(XcpEndpoint endpoint) {
                        onActive(endpoint);
                    }
                })
                .inactiveHandler(new XcpAsyncHandler<XcpEndpoint>() {
                    @Override
                    public void handle(XcpEndpoint endpoint) {
                        onInactive(endpoint);
                    }
                })
                .onlineHandler(new XcpAsyncHandler<DeviceImage>() {
                    @Override
                    public void handle(DeviceImage device) {
                        handler.online(device);
                    }
                })
                .offlineHandler(new XcpAsyncHandler<DeviceImage>() {
                    @Override
                    public void handle(DeviceImage device) {
                        handler.offline(device);
                    }
                })
                .childrenAddedHandler(new XcpAsyncBiHandler<DeviceImage, List<DeviceImage>>() {
                    @Override
                    public void handle(DeviceImage bridge, List<DeviceImage> children) {
                        handler.onChildrenAdded(bridge, children);
                    }
                })
                .childrenRemovedHandler(new XcpAsyncBiHandler<DeviceImage, List<DeviceImage>>() {
                    @Override
                    public void handle(DeviceImage bridge, List<DeviceImage> children) {
                        handler.onChildrenRemoved(bridge, children);
                    }
                })
                .propertiesHandler(new XcpAsyncBiHandler<DeviceImage, List<PropertyOperation>>() {
                    @Override
                    public void handle(DeviceImage device, List<PropertyOperation> properties) {
                        handler.onPropertiesChanged(device, properties);
                    }
                })
                .eventHandler(new XcpAsyncBiHandler<DeviceImage, EventOperation>() {
                    @Override
                    public void handle(DeviceImage device, EventOperation event) {
                        handler.onEventOccurred(device, event);
                    }
                });
    }

    private void onActive(XcpEndpoint endpoint) {
        System.out.println("onActive: " + endpoint.deviceId());

//        endpoint.device().summary().accesspoint(id);
//
//        for (Map.Entry<String, DeviceImage> entry : endpoint.device().children().entrySet()) {
//            String key = entry.getKey();
//            DeviceImage child = entry.getValue();
//            child.summary().accesspoint(key);
//        }
//
//        activedEndpoints.put(endpoint.deviceId(), endpoint);
//
//        if (handler != null) {
//            handler.onActive(endpoint);
//        }
    }

    private void onInactive(XcpEndpoint endpoint) {
        if (endpoint.device() == null) {
            return;
        }

//        System.out.println("onInactive: " + endpoint.deviceId());
//
//        endpoint.device().summary().accesspoint("");
//        for (Map.Entry<String, DeviceImage> entry : endpoint.device().children().entrySet()) {
//            DeviceImage device = entry.getValue();
//            device.summary().accesspoint("");
//        }
//
//        if (handler != null) {
//            handler.onInactive(endpoint);
//        }
//
//        activedEndpoints.remove(endpoint.deviceId());
    }

    private void onGetDevices(GetDevices.Query query, XcpCompletedHandler<IQResult> handler) {
//        List<Summary> list = new ArrayList<>();
//
//        for (XcpEndpoint e: endpoints.values()) {
//            list.add(e.device().summary());
//
//            for (DeviceImage child : e.device().children().values()) {
//                list.add(child.summary());
//            }
//        }
//
//        handler.onSucceed(query.result(list));
    }

//    private void onDeleteDevices(Kickoff.Query query, XcpCompletedHandler<IQResult> handler) {
////        List<Summary> list = endpoints.values().stream().map(e -> e.device().summary()).collect(Collectors.toList());
////        endpoints.values().forEach(e -> list.addAll(e.device().children().values().stream().map(DeviceImage::summary).collect(Collectors.toList())));
////        handler.handle(Future.succeededFuture(query.result(list)));
//        handler.onFailed(new IotError(Status.INTERNAL_ERROR, "not implemented"));
//    }

    private void onGetProperties(GetProperties.Query query, XcpCompletedHandler<IQResult> handler) {
//        XcpEndpoint endpoint = this.activedEndpoints.get(query.to());
//        if (endpoint == null) {
//            handler.onFailed(new XcpException(Status.DEVICE_ID_NOT_EXIST, "get properties failed, endpoint not found"));
//            return;
//        }
//
//        endpoint.execute(query, handler);
    }

    private void onSetProperties(SetProperties.Query query, XcpCompletedHandler<IQResult> handler) {
//        XcpEndpoint endpoint = this.activedEndpoints.get(query.to());
//        if (endpoint == null) {
//            handler.onFailed(new XcpException(Status.DEVICE_ID_NOT_EXIST, "set properties failed, endpoint not found"));
//            return;
//        }
//
//        endpoint.execute(query, handler);
    }

    private void onInvokeActions(InvokeActions.Query query, XcpCompletedHandler<IQResult> handler) {
//        XcpEndpoint endpoint = this.activedEndpoints.get(query.to());
//        if (endpoint == null) {
//            handler.onFailed(new XcpException(Status.DEVICE_ID_NOT_EXIST, "invoke actions failed, endpoint not found"));
//            return;
//        }
//
//        endpoint.execute(query, handler);
    }
}