package cn.geekcity.xiot.spec.status;

import cn.geekcity.xiot.spec.error.IotError;

/**
 * @author ouyang
 */
public class AbstractStatus {

    private int status = Status.COMPLETED;
    private String description;

    public AbstractStatus() {
    }

    public AbstractStatus(int status, String description) {
        this.status = status;
        this.description = description;
    }

    public AbstractStatus(AbstractStatus status) {
        this.status = status.status;
        this.description = status.description;
    }

    public int status() {
        return status;
    }

    public AbstractStatus status(int status) {
        this.status = status;
        return this;
    }


    public AbstractStatus status(int status, String description) {
        this.status = status;
        this.description = description;
        return this;
    }

    public String description() {
        return description;
    }

    public AbstractStatus description(String description) {
        this.description = description;
        return this;
    }

    public AbstractStatus error(IotError error) {
        this.status = error.status();
        this.description = error.description();
        return this;
    }

    public boolean isError() {
        return (status < 0);
    }

    public boolean isNotError() {
        return (status >= 0);
    }

    public boolean isCompleted() {
        return (status == 0);
    }

    public boolean isNotCompleted() {
        return (status == Status.TO_BE_EXECUTE);
    }
}
