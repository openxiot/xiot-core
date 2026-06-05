package cn.geekcity.xiot.utils.cert;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;

public class CertificateReader {

    private CertificateReader() {
    }

    public static Map<String, String> getSubjectBlocking(byte[] deviceCert) throws IOException, CertificateException {
        try (InputStream is = new ByteArrayInputStream(deviceCert)) {
//            try (InputStream is = CertificateReader.class.getResourceAsStream(path)) {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(is);
            String name = cert.getSubjectX500Principal().getName();
            return toMap(name);
        }
    }

    private static Map<String, String> toMap(String name) {
        Map<String, String> values = new HashMap<>();

        String[] attributes = name.split(",");
        for (String attribute : attributes) {
            String[] fields = attribute.split("=");
            if (fields.length == 2) {
                values.put(fields[0], fields[1]);
            }
        }

        return values;
    }
}