package cn.geekcity.xiot.spec.authorization;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 临时授权码
 */
public class TemporaryAuthorizationCode {

    private static final DateFormat FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public TemporaryAuthorizationCode() {
    }

    public TemporaryAuthorizationCode(String code, int accountId, String homeId, long createAt, int expireIn) {
        this.code = code;
        this.accountId = accountId;
        this.homeId = homeId;
        this.createAt(createAt);
        this.expireIn = expireIn;
    }

    // 授权码
    private String code;

    // 账号ID
    private int accountId;

    // 家庭ID
    private String homeId;

    // 创建时间
    private Date createAt = new Date();

    // 过期时间（单位为秒）
    private int expireIn;

    public String code() {
        return code;
    }

    public void code(String code) {
        this.code = code;
    }

    public int accountId() {
        return accountId;
    }

    public void accountId(int accountId) {
        this.accountId = accountId;
    }

    public String homeId() {
        return homeId;
    }

    public void homeId(String homeId) {
        this.homeId = homeId;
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

    public void createAt(long createAt) {
        if (createAt != 0) {
            this.createAt = new Date(createAt);
        }
    }

    public void createAt(String createAt) {
        if (createAt != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.createAt = FORMAT.parse(createAt.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("createAt parser failed: " + e.getMessage());
                this.createAt = null;
            }
        }
    }

    public int expireIn() {
        return expireIn;
    }

    public void expireIn(int expireIn) {
        this.expireIn = expireIn;
    }

    public boolean expired() {
        if (createAt != null) {
            return (createAt.getTime() + expireIn * 1000L) > System.currentTimeMillis();
        }

        return false;
    }
}
