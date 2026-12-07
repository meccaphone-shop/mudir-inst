package com.abdullah.mudirinst;

import android.content.Context;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.util.Base64;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class LoginStore {
    private static final String ALIAS = "mudir_logins_v1";
    private static final String PREF = "logins";

    LoginStore() {
    }

    private static SecretKey key() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        if (!keyStore.containsAlias(ALIAS)) {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
            KeyGenParameterSpec.Builder keySize = new KeyGenParameterSpec.Builder(ALIAS, 3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256);
            if (Build.VERSION.SDK_INT >= 28) {
                keySize.setUnlockedDeviceRequired(true);
            }
            keyGenerator.init(keySize.build());
            keyGenerator.generateKey();
        }
        return (SecretKey) keyStore.getKey(ALIAS, null);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String origin(String str) {
        String str2;
        try {
            if (!Browser.urlAllowed(str)) {
                return null;
            }
            URI uri = new URI(str);
            int port = uri.getPort();
            StringBuilder sb = new StringBuilder();
            sb.append(uri.getScheme().toLowerCase());
            sb.append("://");
            sb.append(uri.getHost().toLowerCase());
            if (port > 0) {
                str2 = ":" + port;
            } else {
                str2 = "";
            }
            sb.append(str2);
            return sb.toString();
        } catch (Exception unused) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized void save(Context context, String str, String str2, String str3) throws Exception {
        synchronized (LoginStore.class) {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(1, key());
            cipher.updateAAD(str.getBytes(StandardCharsets.UTF_8));
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("u", str2);
            jSONObject.put("p", str3);
            byte[] doFinal = cipher.doFinal(jSONObject.toString().getBytes(StandardCharsets.UTF_8));
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("iv", Base64.encodeToString(cipher.getIV(), 2));
            jSONObject2.put("ct", Base64.encodeToString(doFinal, 2));
            jSONObject2.put("t", System.currentTimeMillis());
            context.getSharedPreferences(PREF, 0).edit().putString(str, jSONObject2.toString()).apply();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean has(Context context, String str) {
        return context.getSharedPreferences(PREF, 0).contains(str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized JSONObject open(Context context, String str) throws Exception {
        synchronized (LoginStore.class) {
            String string = context.getSharedPreferences(PREF, 0).getString(str, null);
            if (string == null) {
                return null;
            }
            JSONObject jSONObject = new JSONObject(string);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(2, key(), new GCMParameterSpec(128, Base64.decode(jSONObject.getString("iv"), 2)));
            cipher.updateAAD(str.getBytes(StandardCharsets.UTF_8));
            return new JSONObject(new String(cipher.doFinal(Base64.decode(jSONObject.getString("ct"), 2)), StandardCharsets.UTF_8));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static List<String> sites(Context context) {
        ArrayList arrayList = new ArrayList(context.getSharedPreferences(PREF, 0).getAll().keySet());
        Collections.sort(arrayList);
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void delete(Context context, String str) {
        context.getSharedPreferences(PREF, 0).edit().remove(str).apply();
    }
}
