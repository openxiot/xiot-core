package cn.geekcity.xiot.spec.where;

import java.util.Objects;

public class Somewhere {

    // 在哪里，云端服务用不到此字段
    private Where where;

    // 房间
    private String spaceId;

    // 索引号，用来排序
    private int index;

    public Somewhere() {
    }

    public Somewhere(Where where) {
        this.where = where;
    }

    public Somewhere(Where where, String spaceId, int index) {
        this.where = where;
        this.spaceId = spaceId;
        this.index = index;
    }

    public Somewhere(String spaceId, int index) {
        this.spaceId = spaceId;
        this.index = index;
    }

    public Somewhere(Somewhere other) {
        this.where = other.where;
        this.spaceId = other.spaceId;
        this.index = other.index;
    }

    public Where where() {
        return where;
    }

    public Somewhere where(Where where) {
        this.where = where;
        return this;
    }

    public Somewhere where(String where) {
        if (where != null) {
            this.where = Where.of(where);
        }
        return this;
    }

    public boolean local() {
        if (where != null) {
            return where == Where.LOCAL || where == Where.LOCAL_AND_CLOUD;
        }

        return false;
    }

    public boolean cloud() {
        if (where != null) {
            return where == Where.CLOUD || where == Where.LOCAL_AND_CLOUD;
        }

        return false;
    }

    public String spaceId() {
        return spaceId;
    }

    public Somewhere spaceId(String spaceId) {
        this.spaceId = spaceId;
        return this;
    }

    public int index() {
        return index;
    }

    public Somewhere index(int index) {
        this.index = index;
        return this;
    }

    public boolean change(Somewhere other) {
        if (this == other) {
            return false;
        }

        boolean whereChanged = changeWhere(other.where());
        boolean spaceIdChanged = changeSpaceId(other.spaceId());
        boolean indexChanged = changeIndex(other.index());

        return whereChanged || spaceIdChanged || indexChanged;
    }

    protected boolean changeWhere(Where where) {
        if (this.where == where) {
            return false;
        }

        this.where = where;
        return true;
    }

    protected boolean changeSpaceId(String spaceId) {
        if (Objects.equals(this.spaceId, spaceId)) {
            return false;
        }

        this.spaceId = spaceId;
        return true;
    }

    protected boolean changeIndex(int index) {
        if (this.index == index) {
            return false;
        }

        this.index = index;
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Somewhere)) {
            return false;
        }

        Somewhere somewhere = (Somewhere) o;
        return index == somewhere.index
                && where == somewhere.where
                && Objects.equals(spaceId, somewhere.spaceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(where, spaceId, index);
    }
}
