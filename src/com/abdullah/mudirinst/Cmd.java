package com.abdullah.mudirinst;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashSet;
import java.util.Set;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import org.json.JSONObject;

/** كل أمر لازم: توقيع بمفتاح إنست + مش منتهي + مش مكرر. أي رفض بيتسجل. */
final class Cmd {
    private Cmd() {
    }

    static JSONObject verify(Context context, String id, JSONObject o) {
        if (o == null) {
            return null;
        }
        if (!Pair.linked(context)) {
            reject(context, id, "الجهاز مش مربوط");
            return null;
        }
        long expiresAt = o.optLong("expiresAt", 0L);
        if (expiresAt > 0 && System.currentTimeMillis() > expiresAt) {
            reject(context, id, "الأمر منتهي");
            return null;
        }
        try {
            String type = o.optString("type");
            String pj = o.optString("pj");
            if (Pair.keyMode(context)) {
                String sig = o.optString("sig");
                if (sig.isEmpty()) {
                    reject(context, id, "توقيع ناقص");
                    return null;
                }
                String devUid = Auth.uid(context);
                String canonical = devUid + "\n" + id + "\n" + type + "\n" + pj + "\n" + o.optLong("createdAt") + "\n" + o.optLong("expiresAt");
                Signature s = Signature.getInstance("SHA256withECDSA");
                s.initVerify(KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(Base64.decode(Pair.ownerPub(context), 2))));
                s.update(canonical.getBytes(StandardCharsets.UTF_8));
                if (!s.verify(Base64.decode(sig, 2))) {
                    reject(context, id, "توقيع غير صحيح");
                    return null;
                }
            } else {
                String expect = Pair.tokenHash(context);
                String got = o.optString("tokenHash");
                if (expect.isEmpty() || !expect.equals(got)) {
                    reject(context, id, "الرمز مش مطابق");
                    return null;
                }
            }
            if (executed(context).contains(id)) {
                reject(context, id, "أمر مكرر");
                return null;
            }
            o.put("params", new JSONObject(pj.isEmpty() ? "{}" : pj));
            return o;
        } catch (Exception e) {
            reject(context, id, "تعذر التحقق");
            return null;
        }
    }

    static void markExecuted(Context context, String id) {
        Set<String> set = executed(context);
        set.add(id);
        while (set.size() > 200) {
            String first = set.iterator().next();
            set.remove(first);
        }
        context.getSharedPreferences(Dev.PREFS, 0).edit().putStringSet("done", set).apply();
    }

    private static Set<String> executed(Context context) {
        return new HashSet<>(context.getSharedPreferences(Dev.PREFS, 0).getStringSet("done", new HashSet<String>()));
    }

    private static void reject(Context context, String id, String reason) {
        SessLog.add(context, "رفض أمر " + (id != null && id.length() > 6 ? id.substring(0, 6) : id) + ": " + reason);
    }
}
