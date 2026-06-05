package cn.geekcity.xiot.utils.random;

import java.util.Random;

public final class RandomUtils {

    private RandomUtils() {
    }

    public static byte[] generate(int length) {
        byte[] key = new byte[length];
        Random random = new java.util.Random();
        random.nextBytes(key);
        return key;
    }
}
