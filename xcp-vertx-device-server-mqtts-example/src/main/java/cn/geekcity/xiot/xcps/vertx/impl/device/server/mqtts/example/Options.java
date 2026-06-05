package cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example;

import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.http.ClientAuth;
import io.vertx.core.net.PemKeyCertOptions;
import io.vertx.core.net.PemTrustOptions;
import io.vertx.mqtt.MqttServerOptions;

public class Options {

    public static MqttServerOptions withCertInFile(ClientAuth clientAuth) {
        MqttServerOptions options = new MqttServerOptions();
//        options.setIdleTimeout(70);
//        options.setIdleTimeoutUnit(TimeUnit.SECONDS);

        options.setAutoClientId(true);
        options.setPort(9090);
        options.setMaxMessageSize(1024 * 1024);
        options.setReceiveBufferSize(1024 * 1024 * 8);
        options.setUseWebSocket(true);
        options.setWebSocketMaxFrameSize(1024 * 1024 * 4);

        options.setSsl(true)
                .setPemKeyCertOptions(
                        new PemKeyCertOptions()
                                .setKeyPath("server-key.pem") // 服务端私钥路径
                                .setCertPath("server-cert.pem") // 服务端证书路径
                )
                .setPemTrustOptions(
                        new PemTrustOptions()
                                .addCertPath("intermediate-ca-cert.pem") // 中级证书路径
                                .addCertPath("root-ca-cert.pem") // 根证书路径
                )
                .setClientAuth(clientAuth);

        return options;
    }

    public static MqttServerOptions withCertInResources(ClientAuth clientAuth) {
        MqttServerOptions options = new MqttServerOptions();
//        options.setIdleTimeout(70);
//        options.setIdleTimeoutUnit(TimeUnit.SECONDS);
        options.setAutoClientId(true);
        options.setPort(9090);
        options.setMaxMessageSize(1024 * 1024);
        options.setReceiveBufferSize(1024 * 1024 * 8);
        options.setUseWebSocket(true);
        options.setWebSocketMaxFrameSize(1024 * 1024 * 4);

        options.setSsl(true)
                .setPemKeyCertOptions(
                        new PemKeyCertOptions()
                                .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/server-key.pem"))
                                .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/server-cert.pem"))
                )
                .setPemTrustOptions(
                        new PemTrustOptions()
                                .addCertValue(FileInResources.getInstance().getBufferBlocking("/cert/intermediate-ca-cert.pem")) // 中级证书路径
                                .addCertValue(FileInResources.getInstance().getBufferBlocking("/cert/root-ca-cert.pem")) // 根证书路径
                )
                .setClientAuth(clientAuth);

        return options;
    }

    public static MqttServerOptions withoutCert() {
        MqttServerOptions options = new MqttServerOptions();

//        options.setIdleTimeout(70);
//        options.setIdleTimeoutUnit(TimeUnit.SECONDS);
        options.setAutoClientId(true);
        options.setPort(9090);
//        options.setMaxMessageSize(1024 * 1024);
//        options.setReceiveBufferSize(1024 * 1024 * 8);
        options.setUseWebSocket(true);
//        options.setWebSocketMaxFrameSize(1024 * 1024 * 4);

        options.setSsl(false)
                .setClientAuth(ClientAuth.NONE);

        return options;
    }
}
