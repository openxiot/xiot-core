package cn.geekcity.xiot.xcp.vertx.impl.device.client.ws.example;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.utils.md5.Md5Utils;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetChildren;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.GetAccessKey;
import cn.geekcity.xiot.xcp.vertx.keypair.common.XcpLTSKGetter;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClient;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClientCipher;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.http.HttpClientOptions;
import org.bouncycastle.util.encoders.Base64;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Client extends AbstractVerticle {

    private static final String SERVER_LTPK = "/8meBcfecxNl7pMIO0Zxbhx70A4DSGio7C2H7VzZLB8=";
    private static final String SERIAL_NUMBER = "E0014021600085";
    private static final String DEVICE_TYPE = "urn:homekit-spec:device:lightbulb:00000005:smarthome:bai:1";
    private static final String PRODUCT_ID = "184";
    private static final String SERVER_IP = "127.0.0.1";
    private static final int SERVER_PORT = 8089;
//    private static final String SERVER_IP = "192.168.31.80";
//    private static final int SERVER_PORT = 8080;

    private static class DeviceLTSKGetter implements XcpLTSKGetter {
        private static final String SEED = "/bIPR3NPAHj7nX+zJzpZP9oeb2NZFH4SAUUh3dqp6YI=";
        private static final String LTSK = "yNFU7B5jejb93QBF/w9rt2bv+UvGK/6570Srp+cwok0=";
        private static final String LTPK = "dGnrV8Hs+Z0JUg2QwNLZP/oGiUGiJ8OgCSmCX7juG0A=";

        @Override
        public Ed25519Keypair getKeypair(String deviceId) {
            return new Ed25519Keypair(Base64.decode(SEED));
        }

        @Override
        public Ed25519Keypair getKeypair(DeviceType deviceType) {
            return new Ed25519Keypair(Base64.decode(SEED));
        }
    }

    private XcpDeviceClient client;

    @Override
    public void start() {
        XcpDeviceClientCipher cipher = XcpDeviceClientCipher.create(new DeviceType(DEVICE_TYPE), new DeviceLTSKGetter(), Base64.decode(SERVER_LTPK));

        HttpClientOptions options = new HttpClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS);

        client = XcpDeviceClient.createWs("test",
                vertx,
                options,
                PRODUCT_ID,
                SERIAL_NUMBER,
                DEVICE_TYPE,
                cipher,
                XcpFrameCodecType.CHACHA20_POLY1305);

        client.closeHandler(x -> System.out.println("closed"));
        client.exceptionHandler(x -> System.out.println("exception: " + x.toString()));
        client.addQueryHandler(GetProperties.METHOD, query -> onGetProperties((GetProperties.Query) query));
        client.addQueryHandler(SetProperties.METHOD, query -> onSetProperties((SetProperties.Query) query));
        client.addQueryHandler(GetChildren.METHOD, query -> getGetChildren((GetChildren.Query) query));

        client.connect(SERVER_IP, SERVER_PORT, ar -> {
            if (ar.succeeded()) {
                System.out.println("Connected to a server");
//                showAccessToken();
            } else {
                ar.cause().printStackTrace();
                System.out.println("Failed to connect to a server");
            }
        });
    }

    @Override
    public void stop() {
        client.disconnect();
    }

    private void showAccessToken() {
        GetAccessKey.Query query = new GetAccessKey.Query(client.nextStanzaId());
        client.send(query, ar -> {
           if (ar.succeeded()) {
               GetAccessKey.Result result = (GetAccessKey.Result) ar.result();
               System.out.println("did: " + client.did());
               System.out.println("accessKey: " + result.key());
               System.out.println("accessToken: " + Md5Utils.md5(result.key()));
           } else {
             ar.cause().printStackTrace();
           }
        });
    }

    private void onGetProperties(GetProperties.Query query) {
        for (PropertyOperation o : query.properties()) {
            switch (o.siid()) {
                case 1:
                    onGetAccessoryInformation(o);
                    break;

                case 10:
                    onGetSwitch(o);
                    break;

                default:
                    o.status(Status.SERVICE_NOT_FOUND);
                    o.description("service not found");
                    break;
            }
        }

        client.send(new GetProperties.Result(query.id(), query.properties()));
    }

    private void onGetAccessoryInformation(PropertyOperation o) {
        switch (o.iid()) {
            case 3:
                o.status(Status.PROPERTY_CANNOT_READ);
                o.description("property can not read");
                break;

            case 4:
                o.value("xxxx");
                break;

            case 5:
                o.value("abc");
                break;

            case 6:
                o.value("oo");
                break;

            case 7:
                o.value("0101234");
                break;

            default:
                o.status(Status.PROPERTY_NOT_FOUND);
                o.description("property not found");
                break;
        }
    }

    private void onGetSwitch(PropertyOperation o) {
        switch (o.iid()) {
            case 11:
                o.value(true);
                break;

            default:
                o.status(Status.PROPERTY_NOT_FOUND);
                o.description("property not found");
                break;
        }
    }

    private void onSetProperties(SetProperties.Query query) {
        for (PropertyOperation o : query.properties()) {
            switch (o.siid()) {
                case 1:
                    onSetAccessoryInformation(o);
                    break;

                case 10:
                    onSetSwitch(o);
                    break;

                default:
                    o.status(Status.SERVICE_NOT_FOUND);
                    o.description("service not found");
                    break;
            }
        }

        client.send(new SetProperties.Result(query.id(), query.properties()));
    }

    private void getGetChildren(GetChildren.Query query) {
        Device child = new Device("132s").token("asd6a87wer321sd")
                .summary(new Summary().online(true)
                        .type("urn:homekit-spec:device:switch:00000008:know:ld01:1")
                        .parentId("abc@1")
                        .protocol("zigbee")
                );
        List<Device> childList = new ArrayList<>();
        childList.add(child);
        client.send(query.result(childList));
    }

    private void onSetAccessoryInformation(PropertyOperation o) {
        switch (o.iid()) {
            case 3:
                System.out.println("identify");
                o.status(Status.COMPLETED);
                break;

            case 4:
            case 5:
            case 6:
            case 7:
                o.status(Status.PROPERTY_CANNOT_WRITE);
                o.description("property can not write");
                break;

            default:
                o.status(Status.PROPERTY_NOT_FOUND);
                o.description("property not found");
                break;
        }
    }

    private void onSetSwitch(PropertyOperation o) {
        switch (o.iid()) {
            case 11:
                System.out.println("on: " + o.value());
                o.status(Status.COMPLETED);
                break;

            default:
                o.status(Status.PROPERTY_NOT_FOUND);
                o.description("property not found");
                break;
        }
    }

}