package cn.geekcity.xiot.resty.config.typedef.backend.server;

public class ServerUseKeypair {

    private int port;
    private final int timeout;
    private final String ltpk;
    private final String ltsk;
    private final String seed;

    public ServerUseKeypair(int port, int timeout, String ltpk, String ltsk, String seed) {
        this.port = port;
        this.timeout = timeout;
        this.ltpk = ltpk;
        this.ltsk = ltsk;
        this.seed = seed;
    }

    public ServerUseKeypair port(int port) {
        this.port = port;
        return this;
    }

    public int port() {
        return port;
    }

    public int timeout() {
        return timeout;
    }

    public String ltpk() {
        return ltpk;
    }

    public String ltsk() {
        return ltsk;
    }

    public String seed() {
        return seed;
    }
}
