package cn.geekcity.xiot.xcps.vertx.impl.device.server.wss.example;

import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.http.ClientAuth;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.net.PemKeyCertOptions;
import io.vertx.core.net.PemTrustOptions;
import java.util.concurrent.TimeUnit;

public class Options {

    public static HttpServerOptions withCertInFile(ClientAuth clientAuth) {
        return new HttpServerOptions()
                .setIdleTimeout(70)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setPort(9090)
                .setMaxWebSocketFrameSize(1024 * 1024 * 2)
                .setMaxWebSocketMessageSize(1024 * 1024 * 2 * 4)
                .setSsl(true)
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
                .setClientAuth(clientAuth)
                ;
    }

    public static HttpServerOptions withCertInResources(ClientAuth clientAuth) {
        return new HttpServerOptions()
                .setIdleTimeout(70)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setPort(9090)
                .setMaxWebSocketFrameSize(1024 * 1024 * 2)
                .setMaxWebSocketMessageSize(1024 * 1024 * 2 * 4)
                .setSsl(true)
                .setPemKeyCertOptions(
                        new PemKeyCertOptions()
                                .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/server-key.pem")) // 服务端私钥路径
                                .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/server-cert.pem")) // 服务端证书路径
                )
                .setPemTrustOptions(
                        new PemTrustOptions()
                                .addCertValue(FileInResources.getInstance().getBufferBlocking("/cert/intermediate-ca-cert.pem")) // 中级证书路径
                                .addCertValue(FileInResources.getInstance().getBufferBlocking("/cert/root-ca-cert.pem")) // 根证书路径
                )
                .setClientAuth(clientAuth)
                ;
    }

    public static HttpServerOptions withoutCert() {
        return new HttpServerOptions()
                .setIdleTimeout(70)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setPort(9090)
                .setMaxWebSocketFrameSize(1024 * 1024 * 2)
                .setMaxWebSocketMessageSize(1024 * 1024 * 2 * 4)
                .setSsl(false)
                ;
    }
}
