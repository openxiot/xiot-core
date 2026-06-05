package cn.geekcity.xiot.spec.notice;

import cn.geekcity.xiot.spec.status.AbstractStatus;

public abstract class Notice extends AbstractStatus {

    private Long timestamp;

    public Notice(Long timestamp) {
        this.timestamp = timestamp;
    }

    public Long timestamp() {
        return timestamp;
    }

    public void timestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * main type of main
     * @return type
     */
    public abstract String mainType();

    /**
     * subtype of event
     * @return subtype
     */
    public abstract String subType();
}
