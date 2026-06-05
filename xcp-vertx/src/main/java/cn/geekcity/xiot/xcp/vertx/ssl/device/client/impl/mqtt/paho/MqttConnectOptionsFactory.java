package cn.geekcity.xiot.xcp.vertx.ssl.device.client.impl.mqtt.paho;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;

import javax.net.ssl.SSLSocketFactory;

import static org.eclipse.paho.client.mqttv3.MqttConnectOptions.MQTT_VERSION_3_1_1;

public class MqttConnectOptionsFactory {

    private MqttConnectOptionsFactory() {
    }

    public static MqttConnectOptions create(SSLSocketFactory factory) {
        MqttConnectOptions options = new MqttConnectOptions();

        options.setCleanSession(true);
        options.setAutomaticReconnect(false);
        options.setKeepAliveInterval(60);
//        options.setUserName(username);
//        options.setPassword(password.toCharArray());
        options.setMqttVersion(MqttConnectOptions.MQTT_VERSION_3_1_1);
        options.setSocketFactory(factory);

        return options;
    }
}
