package cn.geekcity.xiot.resty.config.typedef.web;

import cn.geekcity.xiot.resty.config.typedef.web.http.HttpConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.BackendConfig;

public class WebConfig {

    private final HttpConfig http;
    private final BackendConfig backend;

    public WebConfig(HttpConfig http, BackendConfig backend) {
        this.http = http;
        this.backend = backend;
    }

    public HttpConfig http() {
        return http;
    }

    public BackendConfig backend() {
        return backend;
    }
}
