package cn.geekcity.xiot.crypto.srp;

import cn.geekcity.xiot.crypto.integer.BigIntegerUtil;
import cn.geekcity.xiot.crypto.srp.ng.SrpNG;
import cn.geekcity.xiot.crypto.srp.ng.SrpNGFactory;
import cn.geekcity.xiot.crypto.srp.ng.SrpNGType;
//import cn.geekcity.xiot.logger.XLogger;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SrpServer {

    private static final String TAG = "SrpServer";
    private final String username;
    private final String password;
    private final SrpNG ng;
    private MessageDigest digest;
    private BigInteger s;
    private BigInteger v;
    private BigInteger b;
    private BigInteger B;
    private BigInteger u;
    private BigInteger S;
    private byte[] K;
    private byte[] M1;
    private byte[] M2;

    public SrpServer(SrpNGType type, String username, String password) {
        try {
            this.digest = MessageDigest.getInstance("SHA-512");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        this.ng = SrpNGFactory.create(type);
        this.username = username;
        this.password = password;

//        logger.e(TAG, "I: " + username);
//        logger.e(TAG, "P: " + password);
    }

    public void initialize() {
        BigInteger g = ng.g();
        BigInteger N = ng.N();

        s = Srp.generate_s(16);
        v = Srp.generate_v(digest, N, g, s, username, password);
        digest.reset();

        b = Srp.generate_b(32);
        B = Srp.generate_B(digest, N, g, v, b);
        digest.reset();
    }

    public BigInteger get_s() {
        return s;
    }

    public void set_s(BigInteger s) {
        BigInteger g = ng.g();
        BigInteger N = ng.N();

        this.s = s;
        this.v = Srp.generate_v(digest, N, g, s, username, password);
        digest.reset();
    }

    public BigInteger get_v() {
        return v;
    }

    public void set_v(BigInteger v) {
        this.v = v;
    }

    public BigInteger get_b() {
        return b;
    }

    public void set_b(BigInteger b) {
        BigInteger g = ng.g();
        BigInteger N = ng.N();

        this.b = b;
        this.B = Srp.generate_B(digest, N, g, v, b);
        digest.reset();
    }

    public BigInteger get_B() {
        return B;
    }

    public void set_B(BigInteger B) {
        this.B = B;
    }

    public void set_A(BigInteger A) {
        BigInteger N = ng.N();
        BigInteger g = ng.g();

        // u = H(A | B)
        u = Srp.compute_u(digest, N, A, B);
        digest.reset();

        // S = (A * v^u mod N)^b mod N
        S = Srp.compute_server_S(N, v, u, A, b);

        // K = H(S)
        K = Srp.compute_K(digest, S);
        digest.reset();

        // M1 = H(H(N) xor H(g) || H(username) || s || A || B || H(K))
        M1 = Srp.compute_M1(digest, N, g, username, s, A, B, S);
        digest.reset();

        M2 = Srp.compute_M2(digest, A, M1, K);
        digest.reset();
    }

    public void set_A(String A) {
        this.set_A(new BigInteger(A, 16));
    }

    public BigInteger get_u() {
        return u;
    }

    public BigInteger get_S() {
        return S;
    }

    public byte[] get_K() {
        return K;
    }

    public byte[] get_M1() {
        return M1;
    }

    public boolean verify_M1(String M1) {
        BigInteger value = new BigInteger(M1, 16);
        return verify_M1(BigIntegerUtil.toByteArray(value));
    }

    public boolean verify_M1(byte[] M1) {
        if (this.M1 == null) {
            return false;
        }

        if (M1 == null) {
            return false;
        }

        if (this.M1.length != M1.length) {
            return false;
        }

        for (int i = 0; i < this.M1.length; ++i) {
            if (this.M1[i] != M1[i]) {
                return false;
            }
        }

        return true;
    }

    public byte[] get_M2() {
        return M2;
    }
}