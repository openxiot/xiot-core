package cn.geekcity.xiot.spec.user;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class User {

    private static final DateFormat FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private String id;
    private String role;
    private Date notBefore;
    private Date notAfter;
    private int index;
    private String homeId;
    private String spaceId;

    public User(String id) {
        this(id, null, null, "", null, null, 0);
    }

    public User(String id, String homeId) {
        this(id, homeId, null, "", null, null, 0);
    }

    public User(String id, String homeId, String role) {
        this(id, homeId, null, role, null, null, 0);
    }

    public User(String id, String homeId, String spaceId, String role) {
        this(id, homeId, spaceId, role, null, null, 0);
    }

    public User(String id, String homeId, String spaceId, String role, Date notBefore, Date notAfter, int index) {
        this.id = id;
        this.homeId = homeId;
        this.spaceId = spaceId;
        this.role = role;
        this.notBefore = notBefore;
        this.notAfter = notAfter;
        this.index = index;
    }

    public User(User other) {
        this(other.id, other.homeId, other.spaceId, other.role, other.notBefore, other.notAfter, other.index);
    }

    public String id() {
        return id;
    }

    public User id(String id) {
        this.id = id;
        return this;
    }

    public int index() {
        return index;
    }

    public User index(int index) {
        this.index = index;
        return this;
    }

    public String role() {
        return role;
    }

    public User role(String role) {
        this.role = role;
        return this;
    }

    public String spaceId() {
        return spaceId;
    }

    public User spaceId(String spaceId) {
        this.spaceId = spaceId;
        return this;
    }

    public String homeId() {
        return homeId;
    }

    public User homeId(String homeId) {
        this.homeId = homeId;
        return this;
    }

    public Date notBefore() {
        return notBefore;
    }

    public User notBefore(Date notBefore) {
        this.notBefore = notBefore;
        return this;
    }

    public long notBeforeTime() {
        if (notBefore == null) {
            return 0;
        }

        return notBefore.getTime();
    }

    public String notBeforeString() {
        if (notBefore == null) {
            return null;
        }

        return FORMAT.format(notBefore);
    }

    public Date notAfter() {
        return notAfter;
    }

    public User notAfter(Date notAfter) {
        this.notAfter = notAfter;
        return this;
    }

    public long notAfterTime() {
        if (notAfter == null) {
            return 0;
        }

        return notAfter.getTime();
    }

    public String notAfterString() {
        if (notAfter == null) {
            return null;
        }

        return FORMAT.format(notAfter);
    }

    public User notAfter(long notAfter) {
        this.notAfter = new Date(notAfter);
        return this;
    }

    public User notAfter(String notAfter) {
        if (notAfter != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.notAfter = FORMAT.parse(notAfter.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("notAfter parser failed: " + e.getMessage());
                this.notAfter = null;
            }
        }

        return this;
    }

    public User notBefore(long notBefore) {
        this.notBefore = new Date(notBefore);
        return this;
    }

    public User notBefore(String notBefore) {
        if (notBefore != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.notBefore = FORMAT.parse(notBefore.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("notBefore parser failed: " + e.getMessage());
                this.notBefore = null;
            }
        }

        return this;
    }
}
