package cz.trinera.anakon.data_importer.es;

import javax.net.ssl.X509TrustManager;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

public class FingerprintBasedTrustManager implements X509TrustManager {

    byte[] certFingerprint;

    public FingerprintBasedTrustManager(byte[] certFingerprint) {
        this.certFingerprint = certFingerprint;
    }

    @Override
    public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        // do nothing
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        //TODO: enable
        /*for (X509Certificate cert : chain) {
            System.out.println(cert.toString());
            byte[] fingerprint = cert.getPublicKey().getEncoded();
            if (Arrays.equals(fingerprint, certFingerprint)) {
                return; // server's certificate is trusted
            }
        }
        throw new CertificateException("Server's certificate is not trusted");*/
    }

    @Override
    public X509Certificate[] getAcceptedIssuers() {
        return new X509Certificate[0];
    }
}
