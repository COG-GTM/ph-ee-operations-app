package org.apache.fineract.service;

import static org.junit.Assert.assertEquals;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import javax.crypto.Cipher;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.junit.Test;

public class UtilityServiceImplTest {

    @Test
    public void signatureMatchesBareRsaCipherAndRecoversDigest() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        String privateKey = Base64.encodeBase64String(keyPair.getPrivate().getEncoded());
        String payload = "correlation-id:payload";
        String digestHex = new DigestUtils("SHA3-256").digestAsHex(payload);

        String signature = new UtilityServiceImpl().getSignature(payload, privateKey);

        // Output must stay byte-identical to the bare "RSA" cipher used before the transformation was named.
        Cipher legacy = Cipher.getInstance("RSA");
        legacy.init(Cipher.ENCRYPT_MODE, keyPair.getPrivate());
        assertEquals(Base64.encodeBase64String(legacy.doFinal(digestHex.getBytes(StandardCharsets.UTF_8))), signature);

        Cipher verifier = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        verifier.init(Cipher.DECRYPT_MODE, keyPair.getPublic());
        assertEquals(digestHex, new String(verifier.doFinal(Base64.decodeBase64(signature)), StandardCharsets.UTF_8));
    }
}
