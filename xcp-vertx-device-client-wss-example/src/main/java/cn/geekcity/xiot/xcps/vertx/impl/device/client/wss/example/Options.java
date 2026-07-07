package cn.geekcity.xiot.xcps.vertx.impl.device.client.wss.example;

import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.net.PemKeyCertOptions;
import io.vertx.core.net.PemTrustOptions;

import java.util.concurrent.TimeUnit;

public class Options {

    public static HttpClientOptions withCertInFile() {
        return new HttpClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(true)
                .setTrustAll(true)
                .setPemKeyCertOptions(new PemKeyCertOptions()
                        .setKeyPath("client1-key.pem") // 客户端私钥路径
                        .setCertPath("client1-cert.pem")) // 客户端证书路径
                ;
    }

    // 信任任何服务端的证书
//    public static HttpClientOptions withCertInResource() {
//        return new HttpClientOptions()
//                .setIdleTimeout(60)
//                .setIdleTimeoutUnit(TimeUnit.SECONDS)
//                .setSsl(true)
//                .setTrustAll(true)
//                .setPemKeyCertOptions(new PemKeyCertOptions()
//                        .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-key.pem")) // 客户端私钥路径
//                        .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-cert.pem"))) // 客户端证书路径
//                ;
//    }

     // 验证服务端证书（通过setPemTrustOptions，添加签发者证书）
    public static HttpClientOptions withCertInResource() {
        return new HttpClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(true)
                .setPemKeyCertOptions(new PemKeyCertOptions()
                        .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-key.pem")) // 客户端私钥
                        .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-cert.pem"))) // 客户端证书
                .setPemTrustOptions(
                        new PemTrustOptions()
                                .addCertValue(FileInResources.getInstance().getBufferBlocking("/cert/intermediate-ca-cert.pem")) // 中级证书，服务端证书由中级证书签发
                )
                ;
    }

    public static HttpClientOptions withoutAllCert() {
        return new HttpClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(false)
                ;
    }

    public static HttpClientOptions withoutClientCert() {
        return new HttpClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(true)
                ;
    }
}
