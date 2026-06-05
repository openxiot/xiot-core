package cn.geekcity.xiot.spec.app.event.impl;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.EventReceiverType;

public class EventReceiverEventbusImpl implements EventReceiver {

    private String address;

    public EventReceiverEventbusImpl(String address) {
        this.address = address;
    }

    public String address() {
        return address;
    }

    public EventReceiverEventbusImpl address(String address) {
        this.address = address;
        return this;
    }

    @Override
    public EventReceiverType type() {
        return EventReceiverType.EVENTBUS;
    }
}
