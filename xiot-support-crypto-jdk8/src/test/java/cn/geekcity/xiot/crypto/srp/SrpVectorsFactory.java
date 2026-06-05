package cn.geekcity.xiot.crypto.srp;

public class SrpVectorsFactory {

    private SrpVectorsFactory() {
    }

    public static SrpVectors create(SrpVectorsType type) {
        switch (type) {
            case HAP_TEST:
                return new HapTestVectors();

            case HAP_EXAMPLE:
                return new HapExampleVectors();
        }

        throw new IllegalArgumentException("Not found: " + type);
    }
}
