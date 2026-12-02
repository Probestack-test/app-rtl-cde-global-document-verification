package com.probestack.forgestudio.design.security.oauth2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.probestack.forgestudio.design.config.security.OAuth2SecurityProperties;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class OAuth2KeyServiceTest {

    private final OAuth2SecurityProperties properties = new OAuth2SecurityProperties();

    private static String pem(String label, byte[] encoded) {
        return "-----BEGIN " + label + "-----\n" + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(encoded)
                + "\n-----END " + label + "-----";
    }

    @Test
    void aKeyIsMadeAtStartByDefault() {
        OAuth2KeyService service = new OAuth2KeyService(properties);
        service.initialize();

        assertNotNull(service.getSigningKey().getKeyID());
        assertEquals(2048, service.getPublicKey().getModulus().bitLength());
    }

    @Test
    void twoStartsMakeTwoDifferentKeys() {
        OAuth2KeyService one = new OAuth2KeyService(properties);
        OAuth2KeyService two = new OAuth2KeyService(properties);
        one.initialize();
        two.initialize();

        assertTrue(!one.getSigningKey().getKeyID().equals(two.getSigningKey().getKeyID()));
    }

    @Test
    void aKeyFromConfigurationIsUsedAsGiven() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();
        properties.setKeyStrategy(OAuth2SecurityProperties.KeyStrategy.STATIC_CONFIG);
        properties.getRsa().setPrivateKeyPem(pem("PRIVATE KEY", pair.getPrivate().getEncoded()));
        properties.getRsa().setPublicKeyPem(pem("PUBLIC KEY", pair.getPublic().getEncoded()));
        properties.getRsa().setKeyId("shared-key");

        OAuth2KeyService service = new OAuth2KeyService(properties);
        service.initialize();

        assertEquals("shared-key", service.getSigningKey().getKeyID());
        assertEquals(pair.getPublic().getEncoded().length, service.getPublicKey().getEncoded().length);
    }

    @Test
    void aStaticKeyNeedsBothPemValues() {
        properties.setKeyStrategy(OAuth2SecurityProperties.KeyStrategy.STATIC_CONFIG);

        IllegalStateException failure = assertThrows(IllegalStateException.class, () -> new OAuth2KeyService(properties).initialize());

        assertTrue(failure.getCause().getMessage().contains("private-key-pem"));
    }

    @Test
    void anExternalKeySourceIsNotAvailableYet() {
        properties.setKeyStrategy(OAuth2SecurityProperties.KeyStrategy.EXTERNAL);

        assertThrows(IllegalStateException.class, () -> new OAuth2KeyService(properties).initialize());
    }
}
