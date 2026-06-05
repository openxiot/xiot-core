package cn.geekcity.xiot.crypto.integer;

import java.math.BigInteger;
import java.util.Arrays;

public class BigIntegerUtil {

    private BigIntegerUtil() {
    }

    public static byte[] toByteArray(BigInteger i) {
        byte[] array = i.toByteArray();

        if (array[0] == 0) {
            array = Arrays.copyOfRange(array, 1, array.length);
        }

        return array;
    }
}
