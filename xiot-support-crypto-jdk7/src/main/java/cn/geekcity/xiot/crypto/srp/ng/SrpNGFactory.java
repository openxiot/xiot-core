package cn.geekcity.xiot.crypto.srp.ng;

public class SrpNGFactory {

    private SrpNGFactory() {
    }

    public static SrpNG create(SrpNGType type) {
        switch (type) {
            case N3072:
                return new SrpNG3072();
        }

        return null;
    }
}