package cn.geekcity.xiot.spec.product.resource;

import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.timestamp.UpsertTime;
import cn.geekcity.xiot.spec.version.Version;

import java.util.Map;

public class ResourceVersion extends UpsertTime {

    private Version version;
    private Map<String, String> description;
    private String url;
    private long size;
    private String md5;
    private Lifecycle lifecycle;
    private String createBy;
    private String updateBy;

    public ResourceVersion() {
    }

    public ResourceVersion(ResourceVersion x) {
        this.version = x.version;
        this.description = x.description;
        this.url = x.url;
        this.size = x.size;
        this.md5 = x.md5;
        this.lifecycle = x.lifecycle;
        this.createBy = x.createBy;
        this.updateBy = x.updateBy;
        this.createAt = x.createAt;
        this.updateAt = x.updateAt;
    }

    public Version version() {
        return version;
    }

    public ResourceVersion version(Version version) {
        this.version = version;
        return this;
    }

    public Map<String, String> description() {
        return description;
    }

    public ResourceVersion description(Map<String, String> description) {
        this.description = description;
        return this;
    }

    public String url() {
        return url;
    }

    public ResourceVersion url(String url) {
        this.url = url;
        return this;
    }

    public long size() {
        return size;
    }

    public ResourceVersion size(long size) {
        this.size = size;
        return this;
    }

    public String md5() {
        return md5;
    }

    public ResourceVersion md5(String md5) {
        this.md5 = md5;
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ResourceVersion lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public String createBy() {
        return createBy;
    }

    public ResourceVersion createBy(String createBy) {
        this.createBy = createBy;
        return this;
    }

    public String updateBy() {
        return updateBy;
    }

    public ResourceVersion updateBy(String updateBy) {
        this.updateBy = updateBy;
        return this;
    }
}
