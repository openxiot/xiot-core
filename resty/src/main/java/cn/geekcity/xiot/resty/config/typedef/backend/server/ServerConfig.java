package cn.geekcity.xiot.resty.config.typedef.backend.server;

public class ServerConfig {

    private ServerUseCertificate ssl;
    private ServerUseKeypair keypair;

    public ServerConfig(ServerUseCertificate ssl, ServerUseKeypair keypair) {
        this.ssl = ssl;
        this.keypair = keypair;
    }

    public ServerUseCertificate ssl() {
        return ssl;
    }

    public void ssl(ServerUseCertificate ssl) {
        this.ssl = ssl;
    }

    public ServerUseKeypair keypair() {
        return keypair;
    }

    public void keypair(ServerUseKeypair keypair) {
        this.keypair = keypair;
    }
}
