package cn.geekcity.xiot.crypto.srp;

import java.math.BigInteger;

public interface SrpVectors {

    String I();

    String p();
    
    BigInteger s();

    BigInteger v();
    
    BigInteger a();
    
    BigInteger A();
    
    BigInteger b();
    
    BigInteger B();
    
    BigInteger u();
    
    BigInteger S();
    
    BigInteger K();
}