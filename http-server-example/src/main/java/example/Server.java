package example;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Vertx;
import io.vertx.core.http.ClientAuth;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;

/**
 * 注意，生成证书时，需要指定域名，且域名必须和运行时匹配，否则会报错。
 * 1、如本地运行，需要指定域名为 localhost，注意，这里不能使用 127.0.0.1，否则会报错。
 * 2、域名为 tiger.geekcity.cn 时，本地测试时可以修改/etc/hosts
 */
public class Server extends AbstractVerticle {

    @Override
    public void start() {
//        HttpServerOptions options = Options.withCertInFile(ClientAuth.REQUIRED);
        HttpServerOptions options = Options.withCertInResources(ClientAuth.REQUIRED);

        HttpServer server = vertx.createHttpServer(options);

        server.requestHandler(request -> {
            if (request.connection().isSsl()) {
                System.out.println("request connection is SSL");

//                try {
//                    System.out.println("request.connection().sslSession().getProtocol(): " + request.connection().sslSession().getProtocol());
//                    System.out.println("request.connection().sslSession().getCipherSuite(): " + request.connection().sslSession().getCipherSuite());
//                    System.out.println("request.connection().sslSession().getPeerHost(): " + request.connection().sslSession().getPeerHost());
//                    System.out.println("request.connection().sslSession().getPeerPrincipal().getName(): " + request.connection().sslSession().getPeerPrincipal().getName());
//
//                    Certificate[] certificates = request.connection().sslSession().getPeerCertificates();
//                    if (certificates != null && certificates.length > 0) {
//                        for (Certificate certificate : certificates) {
//                            System.out.println("certificate: " + certificate.getClass().getName());
//                            System.out.println(certificate);
//
//                            if (certificate instanceof X509Certificate) {
//                                X509Certificate c = (X509Certificate) certificate;
//                                System.out.println("getIssuerDN: " + c.getIssuerDN());
//                                System.out.println("getIssuerDN.getName: " + c.getIssuerDN().getName());
//                                System.out.println("getSigAlgName: " + c.getSigAlgName());
//                                System.out.println("getSigAlgOID: " + c.getSigAlgOID());
//                                System.out.println("getType: " + c.getType());
//                                System.out.println("getSubjectDN: " + c.getSubjectDN());
//                                System.out.println("getSubjectDN.getName: " + c.getSubjectDN().getName());
//                            }
//                        }
//                    } else {
//                        System.out.println("no certificate");
//                    }
//                } catch (SSLPeerUnverifiedException e) {
//                    e.printStackTrace();
//                }
            } else {
                System.out.println("request connection is not SSL");
            }

            // 在这里可以进行其他业务逻辑处理
            request.response().end("Hello from the server!");
        });

        server.listen(9090, result -> {
            if (result.succeeded()) {
                System.out.println("Server started on port 8080");
            } else {
                System.err.println("Server failed to start: " + result.cause().getMessage());
            }
        });
    }

    public static void main(String[] args) {
        Vertx.vertx().deployVerticle(new Server());
    }
}

