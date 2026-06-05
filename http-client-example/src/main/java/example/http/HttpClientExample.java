package example.http;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.http.HttpClientRequest;
import io.vertx.core.http.HttpClientResponse;
import io.vertx.core.http.HttpMethod;

/**
 * 注意，生成证书时，需要指定域名，且域名必须和运行时匹配，否则会报错。
 * 1、如本地运行，需要指定域名为 localhost，注意这个域名必须和证书中指定的域名一致。
 * 2、域名为 tiger.geekcity.cn 时，本地测试时可以修改/etc/hosts
 */
public class HttpClientExample extends AbstractVerticle {

    @Override
    public void start() {
//        HttpClientOptions options = Options.withCertInFile();
        HttpClientOptions options = Options.withCertInResource();

        vertx.createHttpClient(options)
                .request(HttpMethod.GET, 9090, "localhost", "/a/b")
                .compose(HttpClientRequest::send)
                .compose(HttpClientResponse::body)
                .onSuccess(response -> System.out.println("Received response: " + response.toString()))
                .onFailure(err -> System.out.println("Received error: " + err.getMessage()));
    }

    public static void main(String[] args) {
        Vertx.vertx().deployVerticle(new HttpClientExample());
    }
}
