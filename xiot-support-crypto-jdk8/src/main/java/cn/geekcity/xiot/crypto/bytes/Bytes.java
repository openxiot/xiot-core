package cn.geekcity.xiot.crypto.bytes;

public class Bytes {

    private Bytes() {
    }

    public static byte[] join(byte[] a, byte[] b) {
        byte[] bytes = new byte[a.length + b.length];
        System.arraycopy(a, 0, bytes, 0, a.length);
        System.arraycopy(b, 0, bytes, a.length, b.length);
        return bytes;
    }

    public static byte[] join(byte[] a, byte[] b, byte[] c) {
        byte[] bytes = new byte[a.length + b.length + c.length];
        System.arraycopy(a, 0, bytes, 0, a.length);
        System.arraycopy(b, 0, bytes, a.length, b.length);
        System.arraycopy(c, 0, bytes, a.length + b.length, c.length);
        return bytes;
    }
}
