package cn.geekcity.xiot.resty.service;

import io.vertx.core.eventbus.DeliveryOptions;

public interface ServiceConstant {

    DeliveryOptions OPTIONS_DEFAULT = new DeliveryOptions().setSendTimeout(6000);

    DeliveryOptions OPTIONS_TIMEOUT_10s = new DeliveryOptions().setSendTimeout(10000);

    DeliveryOptions OPTIONS_TIMEOUT_15s = new DeliveryOptions().setSendTimeout(15000);
}
