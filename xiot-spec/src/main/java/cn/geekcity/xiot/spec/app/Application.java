package cn.geekcity.xiot.spec.app;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.timestamp.UpsertTime;

/**
 * @author ouyang
 */
public class Application extends UpsertTime {

    private String appId;
    private String name;
    private EventReceiver eventReceiver;
    private Authorization authorization;
    private String createBy;
    private String organization;

    public Application(String appId, String name, String organization, EventReceiver eventReceiver, Authorization authorization) {
        this.appId = appId;
        this.name = name;
        this.organization = organization;
        this.eventReceiver = eventReceiver;
        this.authorization = authorization;
    }

    public String organization() {
        return organization;
    }

    public Application organization(String organization) {
        this.organization = organization;
        return this;
    }

    public String appId() {
        return appId;
    }

    public Application appId(String appId) {
        this.appId = appId;
        return this;
    }

    public String name() {
        return name;
    }

    public Application name(String name) {
        this.name = name;
        return this;
    }

    public Authorization authorization() {
        return authorization;
    }

    public Application authorization(Authorization authorization) {
        this.authorization = authorization;
        return this;
    }

    public EventReceiver eventReceiver() {
        return eventReceiver;
    }

    public Application eventReceiver(EventReceiver eventReceiver) {
        this.eventReceiver = eventReceiver;
        return this;
    }

    public String createBy() {
        return createBy;
    }

    public Application createBy(String createBy) {
        this.createBy = createBy;
        return this;
    }
}
