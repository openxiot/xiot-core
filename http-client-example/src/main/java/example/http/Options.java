package example.http;

import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.net.PemKeyCertOptions;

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

    public static HttpClientOptions withCertInResource() {
        return new HttpClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(true)
                .setTrustAll(true)
                .setPemKeyCertOptions(new PemKeyCertOptions()
                        .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-key.pem")) // 客户端私钥路径
                        .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/client1-cert.pem"))
                ) // 客户端证书路径
                ;
    }

    public static HttpClientOptions withoutCert() {
        return new HttpClientOptions()
                .setIdleTimeout(60)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setSsl(false)
                ;
    }
}
