package cn.geekcity.xiot.resty.web;

import cn.geekcity.xiot.resty.backend.Backend;
import cn.geekcity.xiot.resty.verticle.IotVerticle;
import cn.geekcity.xiot.resty.web.filter.RestCorsFilter;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;
import org.jboss.resteasy.plugins.server.vertx.VertxRequestHandler;
import org.jboss.resteasy.plugins.server.vertx.VertxResteasyDeployment;

import java.util.List;

public abstract class RestApplication extends IotVerticle {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;
    private final String TAG = this.getClass().getSimpleName();
    protected final Logger logger = LoggerFactory.getLogger(TAG);
    private final Backend backend = backend();
    private HttpServer server;
    private String host;
    private int port;

    public RestApplication(String name) {
        super("web", name);
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }

    private Future<Void> startBackend(JsonObject config) {
        Promise<Void> promise = Promise.promise();

        if (backend != null) {
            logger.info("startBackend: " + backend.getClass().getSimpleName());

            vertx.deployVerticle(backend, new DeploymentOptions().setConfig(config))
                    .onSuccess(x -> {
                        logger.info("startBackend onSuccess, id: " + x);
                        promise.complete();
                    })
                    .onFailure(e -> {
                        logger.info("startBackend onFailure: " + e.getMessage());
                        promise.fail(e);
                    });
        } else {
            promise.complete();
        }

        return promise.future();
    }

    private Future<Void> stopBackend() {
        Promise<Void> promise = Promise.promise();

        if (backend != null) {
            logger.info("stopBackend: " + backend.getClass().getSimpleName());

            if (vertx.deploymentIDs().contains(backend.deploymentID())) {
                vertx.undeploy(backend.deploymentID())
                        .onSuccess(x -> {
                            logger.info("undeploy backend ok!");
                            promise.complete();
                        })
                        .onFailure(e -> {
                            logger.info("undeploy backend onFailure: " + e.getMessage());
                            promise.fail(e);
                        });
            } else {
                promise.complete();
            }
        } else {
            promise.complete();
        }

        return promise.future();
    }

    private Future<Void> startHttpServer(JsonObject config) {
        Promise<Void> promise = Promise.promise();

        logger.info("startHttpServer: " + config);

        HttpServerOptions serverOptions = options();
        this.server = serverOptions == null ? vertx.createHttpServer() : vertx.createHttpServer(serverOptions);
        this.host = config.getString("host", DEFAULT_HOST);
        this.port = config.getInteger("port", DEFAULT_PORT);

        VertxResteasyDeployment deployment = new VertxResteasyDeployment();

        // 启用CORS, 回复的HTTP应答中，包含
        // Access-Control-Allow-Origin: http://localhost:4200
        // Access-Control-Allow-Credentials: true
        deployment.getProviders().add(new RestCorsFilter());
//        deployment.getProviderFactory().register(RestDynamicFeature.class);

        // 作为servlet进行资源的注册，你会发现不能将静态文件（html,images）注册为资源，所以resteasy还提供了filter进行资源的注册，不妨碍其获取静态文件
        // https://blog.csdn.net/he90227/article/details/26716319
        // org.jboss.resteasy.plugins.server.servlet.FilterDispatcher

        // TODO: listen(port)虽然返回是一个Future<HttpServer>，但是会阻塞，BlockedThreadChecker能检查到阻塞了，原因待查！
        this.deployResources(vertx, server, config, deployment)
                .compose(x -> server.requestHandler(new VertxRequestHandler(vertx, deployment)).listen(port))
                .onSuccess(s -> {
                    this.port = s.actualPort();
                    logger.info("startHttpServer onSuccess, port: " + s.actualPort());
                    promise.complete(null);
                })
                .onFailure(e -> {
                    logger.info("startHttpServer failed: " + e);
                    promise.fail(e);
                });

        return promise.future();
    }

    private Future<Void> stopHttpServer() {
        Promise<Void> promise = Promise.promise();

        if (server != null) {
            logger.info("stopHttpServer");
            server.close(promise);
        } else {
            promise.complete();
        }

        return promise.future();
    }

    @Override
    public void start(Promise<Void> promise) {
        logger.info("start: " + config());

        startBackend(config().getJsonObject("backend"))
                .compose(x -> startHttpServer(config().getJsonObject("http", new JsonObject())))
                .onSuccess(x -> {
                    logger.info("start onSuccess!");
                    promise.complete();
                })
                .onFailure(e -> {
                    logger.info("start onFailure: " + e.getMessage());
                    promise.fail(e);
                });
    }

    @Override
    public void stop(Promise<Void> promise) {
        logger.info("stop");

        stopHttpServer()
                .compose(x -> stopBackend())
                .onSuccess(x -> {
                    logger.info("stop onSuccess!");
                    promise.complete();
                })
                .onFailure(e -> {
                    logger.info("stop onFailure: " + e.getMessage());
                    promise.fail(e);
                });
    }

    private Future<Void> deployResources(Vertx vertx, HttpServer server, JsonObject config, VertxResteasyDeployment deployment) {
        Promise<Void> promise = Promise.promise();

        logger.info("deployResources");

        vertx.executeBlocking(
                p -> {
                    deployment.start();

                    for (Object resource : resources(vertx, server, config)) {
                        logger.info("addSingletonResource: " + resource.getClass().getSimpleName());
                        deployment.getRegistry().addSingletonResource(resource);
                    }

                    logger.info("deployResources finished");
                    p.complete();
                },
                promise
        );

        return promise.future();
    }

    protected abstract HttpServerOptions options();

    protected abstract Backend backend();

    protected abstract List<Object> resources(Vertx vertx, HttpServer server, JsonObject config);
}
