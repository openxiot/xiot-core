package cn.geekcity.xiot.resty.example.web.proxy;

import cn.geekcity.xiot.resty.example.service.ExampleService;
import cn.geekcity.xiot.utils.http.HttpResponseHandler;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;

public class ExampleServiceHttpProxy implements ExampleService {

    private static final int DEFAULT_CONNECT_TIMEOUT = 6;
    private static final int DEFAULT_IDLE_TIMEOUT = 6;
    private final WebClient client;
    private final HttpResponseHandler handler = new HttpResponseHandler();

    public ExampleServiceHttpProxy(Vertx vertx, String host, int port) {
        WebClientOptions options = new WebClientOptions();
        options.setSsl(true);
        options.setTrustAll(true);
        options.setUserAgent("proxy/1.0");
        options.setConnectTimeout(DEFAULT_CONNECT_TIMEOUT * 1000);
        options.setIdleTimeout(DEFAULT_IDLE_TIMEOUT);
        options.setKeepAlive(true);
        options.setDefaultHost(host);
        options.setDefaultPort(port);

        this.client = WebClient.create(vertx, options);
    }

    @Override
    public Future<JsonObject> getHealth() {
        Promise<JsonObject> promise = Promise.promise();

        client.get("/console/health")
                .send()
                .onSuccess(x -> handler.handleJsonObjectResponse(promise, x))
                .onFailure(promise::fail);

        return promise.future();
    }

    @Override
    public Future<JsonArray> getPlatforms() {
        Promise<JsonArray> promise = Promise.promise();

        client.get("/console/v1/oauth2/platforms")
                .send()
                .onSuccess(x -> handler.handleJsonArrayResponse(promise, x))
                .onFailure(promise::fail);

        return promise.future();
    }
}
