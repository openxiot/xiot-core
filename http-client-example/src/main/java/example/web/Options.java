package example.web;

import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.net.PemKeyCertOptions;
import io.vertx.ext.web.client.WebClientOptions;

import java.util.concurrent.TimeUnit;

public class Options {

    public static WebClientOptions withCertInFile() {
        return new WebClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(true)
                .setTrustAll(true)
                .setPemKeyCertOptions(new PemKeyCertOptions()
                        .setKeyPath("client1-key.pem") // 客户端私钥路径
                        .setCertPath("client1-cert.pem")) // 客户端证书路径
                ;
    }

    public static WebClientOptions withCertInResource() {
        return new WebClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(true)
                .setTrustAll(true)
                .setPemKeyCertOptions(new PemKeyCertOptions()
                        .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-key.pem")) // 客户端私钥路径
                        .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-cert.pem"))) // 客户端证书路径
                ;
    }

    public static WebClientOptions withoutCert() {
        return new WebClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(false)
                ;
    }
}
