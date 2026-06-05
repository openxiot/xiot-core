package io.vertx.mqtt.impl;

import io.vertx.mqtt.MqttClientOptions;

public class MyMqttClientOptions extends MqttClientOptions {

    private boolean useWebSocket;
    private String websocketPath = "/";

    public MyMqttClientOptions() {
        super();
    }

    public MyMqttClientOptions(MqttClientOptions other) {
        super(other);

        if (other instanceof MyMqttClientOptions) {
            MyMqttClientOptions o = (MyMqttClientOptions) other;
            this.useWebSocket = o.useWebSocket;
            this.websocketPath = o.websocketPath;
        }
    }


    /**
     * enable mqtt over websocket
     *
     * @param useWebSocket use mqtt over websocket
     * @return  MQTT client options instance
     */
    public MyMqttClientOptions setUseWebSocket(boolean useWebSocket) {
        this.useWebSocket = useWebSocket;
        return this;
    }

    /**
     * @return  use mqtt over websocket
     */
    public boolean isUseWebSocket() {
        return useWebSocket;
    }


    /**
     * 设置WebSocket路径。
     *
     * @param websocketPath WebSocket路径
     * @return MQTT客户端配置选项
     */
    public MyMqttClientOptions setWebsocketPath(String websocketPath) {
        this.websocketPath = websocketPath;
        return this;
    }

    /**
     * 获取WebSocket路径。
     *
     * @return WebSocket路径
     */
    public String getWebsocketPath() {
        return websocketPath;
    }
}
