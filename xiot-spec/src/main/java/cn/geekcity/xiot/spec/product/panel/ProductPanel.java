package cn.geekcity.xiot.spec.product.panel;

import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.version.GenericVersion;

import java.util.Arrays;

// 产品控制页
public class ProductPanel {

    private String category;
    private Type type;
    private Web web;
    private MiniApp miniapp;
    private Status status;
    private GenericVersion version;
    private Urn instance;
    private Lifecycle lifecycle;
    private Creator creator;
    private Updater updater;

    public String category() {
        return category;
    }

    public ProductPanel category(String category) {
        this.category = category;
        return this;
    }

    public Type type() {
        return type;
    }

    public ProductPanel type(Type type) {
        this.type = type;
        return this;
    }

    public ProductPanel type(String type) {
        this.type = Type.of(type);
        return this;
    }

    public GenericVersion version() {
        return version;
    }

    public ProductPanel version(GenericVersion version) {
        this.version = version;
        return this;
    }

    public Urn instance() {
        return instance;
    }

    public ProductPanel instance(Urn instanceType) {
        this.instance = instanceType;
        return this;
    }

    public ProductPanel instance(String type) {
        this.instance = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), type);
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ProductPanel lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public ProductPanel lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.fromString(lifecycle);
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public ProductPanel creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public ProductPanel updater(Updater updater) {
        this.updater = updater;
        return this;
    }

    public Web web() {
        return web;
    }

    public ProductPanel web(Web web) {
        this.web = web;
        return this;
    }

    public MiniApp miniapp() {
        return miniapp;
    }

    public ProductPanel miniapp(MiniApp miniapp) {
        this.miniapp = miniapp;
        return this;
    }

    public Status status() {
        return status;
    }

    public ProductPanel status(Status status) {
        this.status = status;
        return this;
    }

    public enum Status {
        GENERATING("generating"),
        GENERATION_FAILED("generation-failed"),
        COMPLETED("completed");

        private final String value;

        Status(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        public static Status of(String value) {
            for (Status status : Status.values()) {
                if (value.equals(status.value)) {
                    return status;
                }
            }

            return Status.COMPLETED;
        }
    }

    public enum Type {
        WEB("web"),
        MINI_APP("miniapp");

        private final String value;

        Type(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        public static Type of(String value) {
            for (Type type : Type.values()) {
                if (value.equals(type.value)) {
                    return type;
                }
            }

            return Type.WEB;
        }
    }

    public static class Web {
        private String format;
        private String url;

        public String format() {
            return format;
        }

        public Web format(String format) {
            this.format = format;
            return this;
        }

        public String url() {
            return url;
        }

        public Web url(String url) {
            this.url = url;
            return this;
        }
    }

    public static class MiniApp {
        private String appId;

        public String appId() {
            return appId;
        }

        public MiniApp appId(String appId) {
            this.appId = appId;
            return this;
        }
    }
}
