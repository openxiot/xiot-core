package cn.geekcity.xiot.spec.app.event.impl;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.EventReceiverType;

/**
 * Author zhanghaitao039
 * create 2021/9/1 3:12 下午
 */
public class EventReceiverHttpImpl implements EventReceiver {

    private String url;

    public EventReceiverHttpImpl(String url) {
        this.url = url;
    }

    public String url() {
        return url;
    }

    public EventReceiverHttpImpl url(String url) {
        this.url = url;
        return this;
    }

    @Override
    public EventReceiverType type() {
        return EventReceiverType.HTTP;
    }
}
