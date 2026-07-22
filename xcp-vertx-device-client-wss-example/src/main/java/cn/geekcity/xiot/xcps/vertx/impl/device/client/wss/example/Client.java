package cn.geekcity.xiot.xcps.vertx.impl.device.client.wss.example;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.utils.md5.Md5Utils;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetChildren;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.GetAccessKey;
import cn.geekcity.xiot.xcp.vertx.ssl.device.client.XcpsDeviceClient;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class Client extends AbstractVerticle {

    private static final String TAG = Client.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);

    private static final String DID = "E0014021600085@184";
    private static final String DEVICE_TYPE = "urn:homekit-spec:device:switch:00000008:fox:fffx:1";
//    private static final String SERVER_IP = "localhost";
//    private static final int SERVER_PORT = 8080;

    private static final String SERVER_IP = "xcp.ap.openxiot.cn";
    private static final int SERVER_PORT = 443;

    private XcpsDeviceClient client;


    @Override
    public void start() {
//        HttpClientOptions options = Options.withCertInFile();
//        HttpClientOptions options = Options.withCertInResource();
//        HttpClientOptions options = Options.withoutAllCert();

        HttpClientOptions options = Options.withoutClientCert();

        client = XcpsDeviceClient.createWs(
                vertx,
                options,
                DID,
                DEVICE_TYPE
        );

        client.closeHandler(x -> System.out.println("closed"));
        client.exceptionHandler(x -> System.out.println("exception: " + x.toString()));
        client.addQueryHandler(GetProperties.METHOD, query -> onGetProperties((GetProperties.Query) query));
        client.addQueryHandler(SetProperties.METHOD, query -> onSetProperties((SetProperties.Query) query));
        client.addQueryHandler(GetChildren.METHOD, query -> getGetChildren((GetChildren.Query) query));

        client.connect(SERVER_IP, SERVER_PORT, ar -> {
            if (ar.succeeded()) {
                logger.info("Connected to a server");
//                showAccessToken();
            } else {
                ar.cause().printStackTrace();
                logger.error("Failed to connect to a server");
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
               logger.info("did: " + client.did());
               logger.info("accessKey: " + result.key());
               logger.info("accessToken: " + Md5Utils.md5(result.key()));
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
        Device child = new Device("132s").key("asd6a87wer321sd")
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
                logger.info("on: " + o.value());
                o.status(Status.COMPLETED);
                break;

            default:
                o.status(Status.PROPERTY_NOT_FOUND);
                o.description("property not found");
                break;
        }
    }
}