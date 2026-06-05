package cn.geekcity.xiot.resty.config.typedef.backend.server;

public class ServerUseCertificate {

    private String host;
    private int port;
    private final int timeout;

    public ServerUseCertificate(String host, int port, int timeout) {
        this.host = host;
        this.port = port;
        this.timeout = timeout;
    }

    public ServerUseCertificate host(String host) {
        this.host = host;
        return this;
    }

    public String host() {
        return host;
    }

    public ServerUseCertificate port(int port) {
        this.port = port;
        return this;
    }

    public int port() {
        return port;
    }

    public int timeout() {
        return timeout;
    }
}
