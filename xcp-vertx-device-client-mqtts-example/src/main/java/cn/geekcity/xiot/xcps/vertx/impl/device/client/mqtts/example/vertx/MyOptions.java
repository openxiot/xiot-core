package cn.geekcity.xiot.xcps.vertx.impl.device.client.mqtts.example.vertx;

import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.net.PemKeyCertOptions;
import io.vertx.core.net.PemTrustOptions;
import io.vertx.mqtt.impl.MyMqttClientOptions;

import java.util.concurrent.TimeUnit;

public class MyOptions {

    public static MyMqttClientOptions withCertInFile(String did, String type) {
        MyMqttClientOptions options = new MyMqttClientOptions();

        options.setKeepAliveInterval(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS);

        options.setSsl(true)
                .setTrustAll(true)
                .setPemKeyCertOptions(new PemKeyCertOptions()
                        .setKeyPath("client1-key.pem") // 客户端私钥路径
                        .setCertPath("client1-cert.pem")) // 客户端证书路径
                ;

        options.setUseWebSocket(true);
        options.setWebsocketPath("/" + did + "/" + type);

        return options;
    }

    // 信任任何服务端的证书
//    public static MyMqttClientOptions withCertInResource() {
//        MqttClientOptions options = new MqttClientOptions();
//
//        options.setIdleTimeout(60)
//                .setIdleTimeoutUnit(TimeUnit.SECONDS);
//
//        options.setSsl(true)
//                .setTrustAll(true)
//                .setPemKeyCertOptions(new PemKeyCertOptions()
//                        .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-key.pem")) // 客户端私钥路径
//                        .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-cert.pem"))) // 客户端证书路径
//                ;
//
//        return options;
//    }

     // 验证服务端证书（通过setPemTrustOptions，添加签发者证书）
    public static MyMqttClientOptions withCertInResource(String did, String type) {
        MyMqttClientOptions options = new MyMqttClientOptions();

        options.setKeepAliveInterval(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS);

        options.setSsl(true)
                .setPemKeyCertOptions(new PemKeyCertOptions()
                        .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-key.pem")) // 客户端私钥
                        .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-cert.pem"))) // 客户端证书
                .setPemTrustOptions(
                        new PemTrustOptions()
                                .addCertValue(FileInResources.getInstance().getBufferBlocking("/cert/intermediate-ca-cert.pem")) // 中级证书，服务端证书由中级证书签发
                )
                ;

        options.setUseWebSocket(true);
        options.setWebsocketPath("/" + did + "/" + type);

        return options;
    }

    public static MyMqttClientOptions withoutCert(String did, String type) {
        MyMqttClientOptions options = new MyMqttClientOptions();

        options.setKeepAliveInterval(60);
        options.setIdleTimeoutUnit(TimeUnit.SECONDS);
        options.setSsl(true);
        options.setTrustAll(true);
        options.setUseWebSocket(true);
        options.setWebsocketPath("/" + did + "/" + type);

        return options;
    }
}