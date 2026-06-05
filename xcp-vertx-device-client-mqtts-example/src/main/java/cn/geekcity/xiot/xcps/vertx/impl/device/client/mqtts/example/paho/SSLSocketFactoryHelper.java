package cn.geekcity.xiot.xcps.vertx.impl.device.client.mqtts.example.paho;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.io.pem.PemReader;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.List;

public class SSLSocketFactoryHelper {

    private static final Class<?> clazz = SSLSocketFactoryHelper.class;
    private static SSLSocketFactoryHelper instance;

    public static SSLSocketFactoryHelper getInstance() {
        synchronized (clazz) {
            if (instance == null) {
                instance = new SSLSocketFactoryHelper();
            }

            return instance;
        }
    }

    private SSLSocketFactoryHelper() {
        // 添加Bouncy Castle作为安全提供者（如果你使用的是非标准库来处理PEM）
        Security.addProvider(new BouncyCastleProvider());
    }

    private Certificate toCertificate(String stringRootCert) throws IOException, CertificateException {
        try (ByteArrayInputStream certPem = new ByteArrayInputStream(stringRootCert.getBytes())) {
            return CertificateFactory.getInstance("X.509").generateCertificate(certPem);
        }
    }

    private PrivateKey toPrivateKey(String stringPrivateKey) throws Exception {
        try (PemReader reader = new PemReader(new InputStreamReader(new ByteArrayInputStream(stringPrivateKey.getBytes())))) {
            byte[] keyBytes = reader.readPemObject().getContent();
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePrivate(keySpec);
        }
    }

    public SSLSocketFactory getSocketFactory(
            final List<String> stringCaCerts,
            final String stringClientCert,
            final String stringClientKey,
            final String password
    ) throws Exception {
        // load client certificate
        X509Certificate cert = (X509Certificate) toCertificate(stringClientCert);

        // load client private key
        PrivateKey privateKey = toPrivateKey(stringClientKey);

        // CA certificate is used to authenticate server
        KeyStore caKs = KeyStore.getInstance(KeyStore.getDefaultType());
        caKs.load(null, null);
        for (int i = 0; i < stringCaCerts.size(); i++) {
            X509Certificate certificate = (X509Certificate) toCertificate(stringCaCerts.get(i));
            String alias = String.format("cert-%d", i);
            caKs.setCertificateEntry(alias, certificate);
        }
        TrustManagerFactory tmf = TrustManagerFactory.getInstance("X509");
        tmf.init(caKs);

        // client key and certificates are sent to server so it can authenticate
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null);
        ks.setCertificateEntry("certificate", cert);
        ks.setKeyEntry("private-key", privateKey, password.toCharArray(), new Certificate[]{cert});
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(ks, password.toCharArray());

        // finally, create SSL socket factory
        SSLContext context = SSLContext.getInstance("TLSv1.2");
        context.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);

        return context.getSocketFactory();
    }
}
