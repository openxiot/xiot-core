package cn.geekcity.xiot.resty.config.typedef.web.http;

import java.util.List;

public class HttpConfig {
    private String host;
    private int port;
    private final List<String> proxy;

    public HttpConfig(String host, int port, List<String> proxy) {
        this.host = host;
        this.port = port;
        this.proxy = proxy;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }

    public HttpConfig host(String host) {
        this.host = host;
        return this;
    }

    public HttpConfig port(int port) {
        this.port = port;
        return this;
    }

    public List<String> proxy() {
        return proxy;
    }
}
