package cn.geekcity.xiot.xcp.netty.ws.example;

import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClient;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClientCipher;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientCipherImpl;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientOptions;
import cn.geekcity.xiot.xcp.netty.device.client.impl.ws.XcpClientWsImpl;
import cn.geekcity.xiot.xcp.netty.device.server.XcpLTSKGetter;
import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.spec.error.IotError;
import org.bouncycastle.util.encoders.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Client {

    private static final String SERVER_LTPK = "/8meBcfecxNl7pMIO0Zxbhx70A4DSGio7C2H7VzZLB8=";
    private static final String SERIAL_NUMBER = "test-wangyafei";
    private static final String DEVICE_TYPE = "urn:knowin-spec:device:door:00000006:know:d2:1";
    private static final int PRODUCT_ID = 421;
    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 9090;

    private static class DeviceLTSKGetter implements XcpLTSKGetter {
        private static final String SEED = "MC42NDI4Nzc3OTMwMDQ3MzQ0";
        private static final String LTSK = "UOoU0Cos1ZF6//9HkyNoPBVQBX1Go+tE5VVGFSQwJGo=";
        private static final String LTPK = "b+Q52llE9dJQU3R5/IpKp6xzHLxLrqWuLPCpfRjXXsc=";

        @Override
        public Ed25519Keypair getKeypair(String deviceId) {
            return new Ed25519Keypair(Base64.decode(SEED));
        }

        @Override
        public Ed25519Keypair getKeypair(DeviceType deviceType) {
            return new Ed25519Keypair(Base64.decode(SEED));
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("hello, world!");

        final Logger logger = LoggerFactory.getLogger("test");
        XcpClientCipher cipher = new XcpClientCipherImpl(new DeviceType(DEVICE_TYPE), new DeviceLTSKGetter(), Base64.decode(SERVER_LTPK));

        XcpClientOptions options = new XcpClientOptions().setIdleTimeSeconds(60);
        final XcpClient client = new XcpClientWsImpl(logger, options, SERIAL_NUMBER, PRODUCT_ID, DEVICE_TYPE, cipher, XcpFrameCodecType.AES_HKDF_SHA1);

        client.connect(SERVER_IP, SERVER_PORT, new XcpCompletedHandler<Void>() {
            @Override
            public void onSucceeded(Void v) {
                client.addQueryHandler(GetProperties.METHOD, new XcpAsyncHandler<IQQuery>() {
                    @Override
                    public void handle(IQQuery value) {
                        GetProperties.Query q = (GetProperties.Query) value;
                        System.out.println("XcpGetProperties: " + q.id());

                        for (PropertyOperation property : q.properties()) {

                            switch (property.iid()) {
                                case 11:
                                    property.value(true);
                                    break;

                                default:
                                    property.value("hello");
                                    break;
                            }
                        }

                        client.sendResult(q.result(q.properties()));
                    }
                });

                client.addQueryHandler(SetProperties.METHOD, new XcpAsyncHandler<IQQuery>() {
                    @Override
                    public void handle(IQQuery value) {
                        SetProperties.Query q = (SetProperties.Query) value;
                        System.out.println("XcpSetProperties: " + q.id());

                        for (PropertyOperation property : q.properties()) {
                            property.status(0);
                        }

                        client.sendResult(q.result(q.properties()));
                    }
                });

                client.addQueryHandler(InvokeActions.METHOD, new XcpAsyncHandler<IQQuery>() {
                    @Override
                    public void handle(IQQuery value) {
                        InvokeActions.Query q = (InvokeActions.Query) value;
                        System.out.println("XcpInvokeAction: " + q.id());
                    }
                });
            }

            @Override
            public void onFailed(IotError e) {
                e.printStackTrace();
            }
        });
    }
}