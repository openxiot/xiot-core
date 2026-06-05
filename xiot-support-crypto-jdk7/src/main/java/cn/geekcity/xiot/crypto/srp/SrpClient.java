package cn.geekcity.xiot.crypto.srp;

import cn.geekcity.xiot.crypto.srp.ng.SrpNG;
import cn.geekcity.xiot.crypto.srp.ng.SrpNGFactory;
import cn.geekcity.xiot.crypto.srp.ng.SrpNGType;
//import cn.geekcity.xiot.logger.XLogger;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SrpClient {

    private static final String TAG = "SrpClient";
    private final String username;
    private final String password;
    private final SrpNG ng;
    private MessageDigest digest;
    private BigInteger s;
    private BigInteger a;
    private BigInteger A;
    private BigInteger u;
    private BigInteger S;
    private byte[] K;
    private byte[] M1;
    private byte[] M2;

    public SrpClient(SrpNGType type, String username, String password) {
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

        a = Srp.generate_a(32);
        A = Srp.generate_A(g, a, N);
    }

    public void set_s(BigInteger salt) {
        this.s = salt;
    }

    public BigInteger get_s() {
        return s;
    }

    public void set_a(BigInteger a) {
        BigInteger g = ng.g();
        BigInteger N = ng.N();

        this.a = a;
        this.A = g.modPow(a, N);
    }

    public BigInteger get_a() {
        return a;
    }

    public void set_A(BigInteger A) {
        this.A = A;
    }

    public BigInteger get_A() {
        return A;
    }

    public void set_B(BigInteger B) {
        BigInteger g = ng.g();
        BigInteger N = ng.N();

        // u = H(A | B)
        u = Srp.compute_u(digest, N, A, B);
        digest.reset();

        // S = (B - k * g^x) ^ (a + u * x) % N
        S = Srp.compute_client_S(digest, username, password, N, g, s, a, u, B);
        digest.reset();

        // K = H(S)
        K = Srp.compute_K(digest, S);
        digest.reset();

        // M1
        M1 = Srp.compute_M1(digest, N, g, username, s, A, B, S);
        digest.reset();

        // M2
        M2 = Srp.compute_M2(digest, A, M1, K);
        digest.reset();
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

    public byte[] get_M2() {
        return M2;
    }
}