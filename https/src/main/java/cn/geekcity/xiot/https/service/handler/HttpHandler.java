package cn.geekcity.xiot.https.service.handler;

import io.vertx.ext.web.Router;

public interface HttpHandler {

    void initialize(Router router);
}
