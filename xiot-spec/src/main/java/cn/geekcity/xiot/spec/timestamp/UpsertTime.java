package cn.geekcity.xiot.spec.timestamp;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class UpsertTime {

    private static final DateFormat FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    protected Date updateAt = new Date();
    protected Date createAt = new Date();

    public Date updateAt() {
        return updateAt;
    }

    public long updateAtTime() {
        if (updateAt == null) {
            return 0;
        }

        return updateAt.getTime();
    }

    public String updateAtString() {
        if (updateAt == null) {
            return null;
        }

        return FORMAT.format(updateAt);
    }

    public UpsertTime updateAt(Date updateAt) {
        this.updateAt = updateAt;
        return this;
    }

    public UpsertTime updateAt(long updateAt) {
        if (updateAt != 0) {
            this.updateAt = new Date(updateAt);
        }

        return this;
    }

    public UpsertTime updateAt(String updateAt) {
        if (updateAt != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.updateAt = FORMAT.parse(updateAt.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("updateAt parser failed: " + e.getMessage());
                this.updateAt = null;
            }
        }

        return this;
    }

    public Date createAt() {
        return createAt;
    }

    public long createAtTime() {
        if (createAt == null) {
            return 0;
        }

        return createAt.getTime();
    }

    public String createAtString() {
        if (createAt == null) {
            return null;
        }

        return FORMAT.format(createAt);
    }

    public void createAt(Date createAt) {
        this.createAt = createAt;
    }

    public UpsertTime createAt(long createAt) {
        if (createAt != 0) {
            this.createAt = new Date(createAt);
        }

        return this;
    }

    public UpsertTime createAt(String createAt) {
        if (createAt != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.createAt = FORMAT.parse(createAt.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("createAt parser failed: " + e.getMessage());
                this.createAt = null;
            }
        }

        return this;
    }
}
