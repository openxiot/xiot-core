package cn.geekcity.xiot.spec.operation;

import cn.geekcity.xiot.spec.status.AbstractStatus;

import java.util.Objects;

/**
 * @author ouyang
 */
public abstract class AbstractOperation extends AbstractStatus {

    public AbstractOperation() {
    }

    public AbstractOperation(int status, String description) {
        super(status, description);
    }

    public abstract String toString(boolean pretty, boolean tab);

    public String did() {
        return "";
    }

    public int siid() {
        return 0;
    }

    public int iid() {
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return Objects.equals(this.toString(), o.toString());
    }
}