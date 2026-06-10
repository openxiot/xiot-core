package cn.geekcity.xiot.spec.product.firmware;

import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.version.GenericVersion;

public class ProductFirmwareInstance {

    private Lifecycle lifecycle;
    private GenericVersion version;
    private int minUpgradeVersionCode;
    private ProductFirmware.Type type;
    private FirmwareSimple simple;
    private Creator creator;
    private Updater updater;

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ProductFirmwareInstance lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public ProductFirmwareInstance lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.fromString(lifecycle);
        return this;
    }

    public GenericVersion version() {
        return version;
    }

    public ProductFirmwareInstance version(GenericVersion version) {
        this.version = version;
        return this;
    }

    public int minUpgradeVersionCode() {
        return minUpgradeVersionCode;
    }

    public ProductFirmwareInstance minUpgradeVersionCode(int minUpgradeVersionCode) {
        this.minUpgradeVersionCode = minUpgradeVersionCode;
        return this;
    }

    public ProductFirmware.Type type() {
        return type;
    }

    public ProductFirmwareInstance type(ProductFirmware.Type type) {
        this.type = type;
        return this;
    }

    public FirmwareSimple simple() {
        return simple;
    }

    public ProductFirmwareInstance simple(FirmwareSimple simple) {
        this.simple = simple;
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public ProductFirmwareInstance creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public ProductFirmwareInstance updater(Updater updater) {
        this.updater = updater;
        return this;
    }

    public static class FirmwareSimple {
        private String memo;
        private String url;
        private Long size;
        private String md5;
        public String url() {
            return url;
        }

        public FirmwareSimple url(String url) {
            this.url = url;
            return this;
        }

        public Long size() {
            return size;
        }

        public FirmwareSimple size(Long size) {
            this.size = size;
            return this;
        }

        public String md5() {
            return md5;
        }

        public FirmwareSimple md5(String md5) {
            this.md5 = md5;
            return this;
        }

        public String memo() {
            return memo;
        }

        public FirmwareSimple memo(String memo) {
            this.memo = memo;
            return this;
        }
    }
}
