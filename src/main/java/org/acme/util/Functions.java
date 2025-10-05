package org.acme.util;

import org.acme.entity.User;
import org.acme.service.UserService;

import java.io.FileInputStream;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Objects;

public class Functions {

    // TODO: change
    public static final String PKEY_PATH = "creds/privateKey.pem";

    public static User resolveUser(String email) {
        return User.findByEmail(email).orElseThrow(() -> new RuntimeException("No user found"));
    }

    public static PrivateKey loadPrivateKey() {
        try {
            FileInputStream fis = new FileInputStream(PKEY_PATH);
            byte[] encodedKey = new byte[fis.available()];
            fis.read(encodedKey);
            fis.close();

            KeyFactory factory = KeyFactory.getInstance("RSA");
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encodedKey);
            RSAPrivateKey pKey = (RSAPrivateKey) factory.generatePrivate(keySpec);
            return pKey;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

}
