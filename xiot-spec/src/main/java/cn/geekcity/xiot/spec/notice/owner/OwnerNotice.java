package cn.geekcity.xiot.spec.notice.owner;

import cn.geekcity.xiot.spec.notice.Notice;

/**
 * @author ouyang
 */
public abstract class OwnerNotice extends Notice {

    private String appId;

    private String ownerId;

    private String userId;

    public OwnerNotice() {
        super(System.currentTimeMillis());
    }

    public OwnerNotice(String appId, String ownerId, String userId) {
        this(System.currentTimeMillis(), appId, ownerId, userId);
    }

    public OwnerNotice(Long timestamp, String appId, String ownerId, String userId) {
        super(timestamp);
        this.appId = appId;
        this.ownerId = ownerId;
        this.userId = userId;
    }

    public String appId() {
        return appId;
    }

    public String ownerId() {
        return ownerId;
    }

    public String userId() {
        return userId;
    }

    public OwnerNotice appId(String appId) {
        this.appId = appId;
        return this;
    }

    public OwnerNotice ownerId(String ownerId) {
        this.ownerId = ownerId;
        return this;
    }

    public OwnerNotice userId(String userId) {
        this.userId = userId;
        return this;
    }

    public OwnerNotice status(int status) {
        super.status(status);
        return this;
    }

    public OwnerNotice description(String description) {
        super.description(description);
        return this;
    }

    @Override
    public String mainType() {
        return "owner";
    }
}
