package cn.geekcity.xiot.crypto.srp;

import cn.geekcity.xiot.crypto.integer.BigIntegerUtil;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Random;

public class Srp {

    private static final String TAG = "Srp";

    public static BigInteger generate_s(int length) {
        return generateValue(length);
    }

    public static BigInteger generate_b(int length) {
        return generateValue(length);
    }

    public static BigInteger generate_a(int length) {
        return generateValue(length);
    }

    public static BigInteger generate_A(BigInteger g, BigInteger a, BigInteger N) {
        return g.modPow(a, N);
    }

    public static BigInteger generate_B(MessageDigest digest, BigInteger N, BigInteger g, BigInteger v, BigInteger b) {
        BigInteger k = compute_k(digest, N, g);

        return g.modPow(b, N).add(v.multiply(k)).mod(N);
    }

    // u = H(A | B)
    public static BigInteger compute_u(MessageDigest digest,
                                       BigInteger N,
                                       BigInteger A,
                                       BigInteger B) {
        int padLength = (N.bitLength() + 7) / 8;

        byte[] _A = getPadded(A, padLength);
        byte[] _B = getPadded(B, padLength);

        digest.update(_A);
        digest.update(_B);

        return new BigInteger(1, digest.digest());
    }

    public static BigInteger generate_v(MessageDigest digest, BigInteger N, BigInteger g, BigInteger salt, String userID, String password) {
        byte[] userIDBytes = null;

        if (userID != null) {
            userIDBytes = userID.getBytes(StandardCharsets.UTF_8);
        }

        byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);

        byte[] saltBytes = salt.toByteArray();
        if (saltBytes[0] == 0) {
            byte[] tmp = new byte[saltBytes.length - 1];
            System.arraycopy(saltBytes, 1, tmp, 0, tmp.length);
            saltBytes = tmp;
        }

        return generate_v(digest, N, g, saltBytes, userIDBytes, passwordBytes);
    }

    private static BigInteger generate_v(MessageDigest digest,
                                        BigInteger N,
                                        BigInteger g,
                                        final byte[] salt,
                                        final byte[] userID,
                                        final byte[] password) {
        if (salt == null) {
            throw new IllegalArgumentException("The salt 's' must not be null");
        }

        if (password == null) {
            throw new IllegalArgumentException("The password 'P' must not be null");
        }

        // Compute the password key 'x'
        BigInteger x = compute_x(digest, salt, userID, password);

        return compute_v(N, g, x);
    }

    // Computes x = H(s | H(I | ":" | P))
    private static BigInteger compute_x(final MessageDigest digest,
                                        final byte[] salt,
                                        final byte[] username,
                                        final byte[] password) {
        digest.update(username);
        digest.update((byte)':');
        digest.update(password);

        byte[] output = digest.digest();

        digest.update(salt);
        output = digest.digest(output);

        return new BigInteger(1, output);
    }

    private static BigInteger compute_v(final BigInteger N,
                                       final BigInteger g,
                                       final BigInteger x) {
        return g.modPow(x, N);
    }

    public static BigInteger compute_client_S(MessageDigest digest,
                                              String userId,
                                              String password,
                                              BigInteger N,
                                              BigInteger g,
                                              BigInteger s,
                                              BigInteger a,
                                              BigInteger u,
                                              BigInteger B) {
        byte[] I = null;

        if (userId != null) {
            I = userId.getBytes(StandardCharsets.UTF_8);
        }

        byte[] P = password.getBytes(StandardCharsets.UTF_8);

        byte[] saltBytes = s.toByteArray();
        if (saltBytes[0] == 0) {
            byte[] tmp = new byte[saltBytes.length - 1];
            System.arraycopy(saltBytes, 1, tmp, 0, tmp.length);
            saltBytes = tmp;
        }

        return compute_client_S(digest, I, P, N, g, saltBytes, a, u, B);
    }

    // S = (B - k * g^x) ^ (a + u * x) % N
    private static BigInteger compute_client_S(MessageDigest digest,
                                               byte[] userId,
                                               byte[] password,
                                               BigInteger N,
                                               BigInteger g,
                                               byte[] salt,
                                               BigInteger a,
                                               BigInteger u,
                                               BigInteger B) {
        if (salt == null) {
            throw new IllegalArgumentException("The salt 's' must not be null");
        }

        if (password == null) {
            throw new IllegalArgumentException("The password 'P' must not be null");
        }

        BigInteger k = compute_k(digest, N, g);
        BigInteger x = compute_x(digest, salt, userId, password);
        BigInteger t1 = g.modPow(x, N).multiply(k).mod(N);
        BigInteger t2 = B.subtract(t1);
        BigInteger t3 = a.add(u.multiply(x));
        return t2.modPow(t3, N);
    }

    // S = (A * v^u mod N)^b mod N
    public static BigInteger compute_server_S(final BigInteger N,
                                              final BigInteger v,
                                              final BigInteger u,
                                              final BigInteger A,
                                              final BigInteger b) {
//        BigInteger t1 = v.modPow(u, ng.N());
//        BigInteger t2 = A.multiply(t1);
//        S = t2.modPow(b, ng.N());

        return v.modPow(u, N).multiply(A).modPow(b, N);
    }

    public static byte[] compute_K(MessageDigest digest, final BigInteger S) {
        return digest.digest(BigIntegerUtil.toByteArray(S));
    }

    /**
     * Calculates M1 according to the following formula:
     * <p>
     * M1 = H(H(N) xor H(g) | H(username) | s | A | B | H(S)
     *
     * @param digest  digest
     * @param N  N
     * @param g  g
     * @param username  username
     * @param s  s
     * @param A  A
     * @param B  B
     * @param S  S
     * @return byte[]
     */
    public static byte[] compute_M1(MessageDigest digest,
                                    BigInteger N,
                                    BigInteger g,
                                    String username,
                                    BigInteger s,
                                    BigInteger A,
                                    BigInteger B,
                                    BigInteger S) {
        digest.update(BigIntegerUtil.toByteArray(N));
        byte[] hN = digest.digest();

        digest.update(BigIntegerUtil.toByteArray(g));
        byte[] hg = digest.digest();

        byte[] hNhg = xor(hN, hg);

        digest.update(username.getBytes(StandardCharsets.UTF_8));
        byte[] hu = digest.digest();

        digest.update(BigIntegerUtil.toByteArray(S));
        byte[] hS = digest.digest();

        digest.update(hNhg);
        digest.update(hu);
        digest.update(BigIntegerUtil.toByteArray(s));
        digest.update(BigIntegerUtil.toByteArray(A));
        digest.update(BigIntegerUtil.toByteArray(B));
        digest.update(hS);

        return digest.digest();
    }

    // M2 = H(A | M1 | K)
    public static byte[] compute_M2(MessageDigest digest, BigInteger A, byte[] M1, byte[] K) {
        digest.update(BigIntegerUtil.toByteArray(A));
        digest.update(M1);
        digest.update(K);

        return digest.digest();
    }

    private static byte[] xor(byte[] b1, byte[] b2) {
        byte[] result = new byte[b1.length];
        for (int i = 0; i < b1.length; i++) {
            result[i] = (byte) (b1[i] ^ b2[i]);
        }

        return result;
    }

    private static BigInteger generateValue(int length) {
        return BigInteger.probablePrime(8 * length, new Random());
    }

    private static BigInteger compute_k(final MessageDigest digest,
                                        final BigInteger N,
                                        final BigInteger g) {

        return hashPaddedPair(digest, N, N, g);
    }

    private static BigInteger hashPaddedPair(final MessageDigest digest,
                                             final BigInteger N,
                                             final BigInteger n1,
                                             final BigInteger n2) {

        final int padLength = (N.bitLength() + 7) / 8;
        byte[] n1_bytes = getPadded(n1, padLength);
        byte[] n2_bytes = getPadded(n2, padLength);

        digest.update(n1_bytes);
        digest.update(n2_bytes);

        return new BigInteger(1, digest.digest());
    }

    private static byte[] getPadded(final BigInteger n, final int length) {
//        byte[] bs = bigIntegerToUnsignedByteArray(n);
        byte[] bs = BigIntegerUtil.toByteArray(n);

        if (bs.length < length) {
            byte[] tmp = new byte[length];
            System.arraycopy(bs, 0, tmp, length - bs.length, bs.length);
            bs = tmp;
        }

        return bs;
    }

    private static byte[] bigIntegerToUnsignedByteArray(final BigInteger value) {
        byte[] bytes = value.toByteArray();

        // remove leading zero if any
        if (bytes[0] == 0) {
            byte[] tmp = new byte[bytes.length - 1];
            System.arraycopy(bytes, 1, tmp, 0, tmp.length);
            return tmp;
        }

        return bytes;
    }
}