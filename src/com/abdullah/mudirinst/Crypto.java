package com.abdullah.mudirinst;

import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONObject;

/** تشفير نتايج المهام بمفتاح إنست العام: محدش يقراها غير إنست. */
final class Crypto {
    private Crypto() {
    }

    /** تشفير بمفتاح مشتق من رمز الربط (وضع الكود). */
    static JSONObject sealCode(byte[] key, String plain) throws Exception {
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        JSONObject out = new JSONObject();
        out.put("n", Base64.encodeToString(iv, Base64.NO_WRAP));
        out.put("c", Base64.encodeToString(ct, Base64.NO_WRAP));
        return out;
    }

    /** ECDH مؤقت + SHA-256 + AES-256-GCM. المفتاح المستخدم مرة واحدة لكل نتيجة. */
    static JSONObject seal(String ownerPubB64, String plain) throws Exception {
        PublicKey owner = KeyFactory.getInstance("EC")
                .generatePublic(new X509EncodedKeySpec(Base64.decode(ownerPubB64, 2)));
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
        kpg.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair eph = kpg.generateKeyPair();
        KeyAgreement ka = KeyAgreement.getInstance("ECDH");
        ka.init(eph.getPrivate());
        ka.doPhase(owner, true);
        byte[] shared = ka.generateSecret();
        byte[] ephPub = eph.getPublic().getEncoded();
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(shared);
        md.update(ephPub);
        byte[] key = md.digest();
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        JSONObject out = new JSONObject();
        out.put("e", Base64.encodeToString(ephPub, Base64.NO_WRAP));
        out.put("n", Base64.encodeToString(iv, Base64.NO_WRAP));
        out.put("c", Base64.encodeToString(ct, Base64.NO_WRAP));
        return out;
    }
}
