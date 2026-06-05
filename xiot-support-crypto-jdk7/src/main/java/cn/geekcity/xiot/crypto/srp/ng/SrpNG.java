package cn.geekcity.xiot.crypto.srp.ng;

import java.math.BigInteger;

public interface SrpNG {

    BigInteger N();

    BigInteger g();

    byte[] ng_digest();

    byte[] ng_digest_xor();
}