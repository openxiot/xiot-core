package example.web;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Vertx;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;

/**
 * 注意，生成证书时，需要指定域名，且域名必须和运行时匹配，否则会报错。
 * 如本地运行，需要指定域名为 localhost。
 */
public class WebClientExample extends AbstractVerticle {

    @Override
    public void start() {
//        WebClientOptions options = Options.withCertInFile();
        WebClientOptions options = Options.withCertInResource();

        WebClient.create(vertx, options)
                .getAbs(String.format("https://localhost:%d/a/b", 9090))
                .send()
                .onSuccess(response -> {
                    if (response.statusCode() == 200) {
                        System.out.println("Received response: " + response.bodyAsString());
                    } else if (response.statusCode() == 401) {
                        System.out.println("Received error: Unauthorized");
                    } else {
                        System.out.println("Received error: " + response.statusMessage());
                    }
                })
                .onFailure(err -> {
                    System.out.println("Received error: " + err.getMessage());
                });
    }

    public static void main(String[] args) {
        Vertx.vertx().deployVerticle(new WebClientExample());
    }
}
