package com.abdullah.mudirinst;

import android.content.Context;
import android.service.notification.StatusBarNotification;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.json.JSONObject;

/**
 * دفع الأحداث: إشعار مطابق للفلتر بيتقفل بمفتاح إنست ويتكتب في /ev/<devUid>/<eventId>.
 * كل الفلتر في الثوابت اللي تحت. اللي مش مطابق بيترمى قبل أي تسجيل،
 * ومحتوى أي باكدج فيها كود تحقق أو باسورد بيترمى قبل ما يتقفل.
 */
final class Events {
    private Events() {
    }

    /** باكدجات الدفع والبنوك بالاسم الكامل. وسّع من هنا. */
    static final String[] PAY_PKGS = {
            "com.vodafone.cash", "com.etisalat.cash", "com.orange.cash", "com.valu", "com.instapay",
            "com.fawry", "com.paymob", "com.banquemisr", "com.qnb", "com.cib", "com.nbe", "com.misr",
            "com.alexbank", "com.adib", "com.hsbc", "com.paypal", "com.google.android.apps.walletnfcrel",
            "com.samsung.android.spay"
    };

    /** وأي باكدج فيها واحدة من الكلمات دي بتتحسب دفع كمان. */
    static final String[] PAY_WORDS = {"bank", "wallet", "pay", "cash", "meps", "meeza", "instapay", "fawry", "valu"};

    /** حاجات ما بتتبعتش أبدًا مهما كان الفلتر: باسوردات، مصادقة، أكواد، إعدادات، متجر. */
    static final String[] NEVER = {
            "1password", "bitwarden", "lastpass", "keepass", "dashlane", "enpass", "authy", "authenticator",
            "otp", "com.android.settings", "packageinstaller", "permissioncontroller", "com.android.vending"
    };

    /** واتساب: فردي بس. */
    static final String[] WHATSAPP = {"com.whatsapp", "com.whatsapp.w4b"};

    /** أقصى عدد أحداث محفوظة في القاعدة؛ الأقدم بيتمسح. */
    static final int KEEP = 50;

    /**
     * باكدجات الدفع/البنوك مسموحة هنا حتى لو كانت على قايمة الحجب العامة،
     * لأن ده الفلتر اللي المالك طلبه بنفسه. غيّرها لـ false لو عايز الحجب يمنعها.
     */
    static final boolean PAY_OVERRIDES_BLOCK = true;

    /** أي حاجة شكلها كود تحقق بتترمي، حتى لو الباكدج مسموحة. */
    private static final Pattern SECRET = Pattern.compile(
            "(?i)(otp|one[\\s-]?time|verification code|security code|code is|do not share|never share"
                    + "|رمز|كود التحقق|كود الدخول|لا تشارك|متشاركش)");

    static final SecureRandom RND = new SecureRandom();
    static volatile int pushed = 0;
    static volatile int failed = 0;
    static volatile String lastError = "";

    /** قرار على مستوى الباكدج بس، من غير ما نلمس محتوى الإشعار. */
    static boolean wanted(StatusBarNotification sbn, String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return false;
        }
        String p = pkg.toLowerCase(Locale.US);
        for (String n : NEVER) {
            if (p.contains(n)) {
                return false;
            }
        }
        for (String w : WHATSAPP) {
            if (p.equals(w)) {
                String sc = sbn == null || sbn.getNotification() == null ? null : sbn.getNotification().getShortcutId();
                /* المحادثة الجماعية shortcutها بينتهي بـ @g.us، والفردية بـ @s.whatsapp.net.
                   لو مفيش shortcut خالص، بنرمي: مش هنبعت حاجة مش متأكدين إنها فردية. */
                return sc != null && sc.endsWith("@s.whatsapp.net");
            }
        }
        for (String x : PAY_PKGS) {
            if (p.equals(x)) {
                return true;
            }
        }
        for (String x : PAY_WORDS) {
            if (p.contains(x)) {
                return true;
            }
        }
        return false;
    }

    /** يبني الحدث ويقفله ويكتبه، وبعدين ينضّف الأقدم. أي فشل بيتسجل من غير محتوى. */
    static void push(Context context, StatusBarNotification sbn, String pkg, String title, String text) {
        try {
            if (!Pair.keyMode(context)) {
                return;
            }
            String all = (title == null ? "" : title) + " " + (text == null ? "" : text);
            if (SECRET.matcher(all).find()) {
                return;
            }
            if (!PAY_OVERRIDES_BLOCK && Extras.blocked(pkg)) {
                return;
            }
            long at = sbn != null && sbn.getPostTime() > 0L ? sbn.getPostTime() : System.currentTimeMillis();
            String id = Long.toString(at, 36) + "-" + rand();
            JSONObject payload = new JSONObject();
            payload.put("id", id);
            payload.put("pkg", pkg);
            payload.put("ts", at);
            payload.put("title", cut(title, 200));
            payload.put("text", cut(text, 600));
            JSONObject env = Crypto.seal(Pair.ownerPub(context), payload.toString());
            env.put("m", "key");
            JSONObject record = new JSONObject();
            /* الوقت في الواضح عشان القاعدة تقدر ترتّب عليه (indexOn)، والمحتوى جوّه المقفول. */
            record.put("at", at);
            record.put("enc", env);
            Net.put(context, "/ev/" + Auth.uid(context) + "/" + id, record.toString());
            pushed++;
            trim(context);
        } catch (Throwable t) {
            failed++;
            lastError = t.getClass().getSimpleName() + ": " + cut(t.getMessage(), 120);
        }
    }

    /** بيسيب أحدث KEEP حدث ويمسح الباقي. المفاتيح مرتبة زمنيًا لأنها بتبدأ بالوقت. */
    private static void trim(Context context) {
        try {
            String body = Net.getShallow(context, "/ev/" + Auth.uid(context));
            if (body == null || body.trim().isEmpty() || "null".equals(body.trim())) {
                return;
            }
            JSONObject keys = new JSONObject(body);
            List<String> ids = new ArrayList<String>();
            Iterator<String> it = keys.keys();
            while (it.hasNext()) {
                ids.add(it.next());
            }
            if (ids.size() <= KEEP) {
                return;
            }
            Collections.sort(ids);
            int drop = ids.size() - KEEP;
            for (int i = 0; i < drop; i++) {
                try {
                    Net.del(context, "/ev/" + Auth.uid(context) + "/" + ids.get(i));
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static JSONObject stats() {
        JSONObject o = new JSONObject();
        try {
            o.put("pushed", pushed);
            o.put("failed", failed);
            o.put("lastError", lastError);
            o.put("keep", KEEP);
        } catch (Throwable ignored) {
        }
        return o;
    }

    private static String rand() {
        String alphabet = "0123456789abcdefghijklmnopqrstuvwxyz";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            sb.append(alphabet.charAt(RND.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    private static String cut(String s, int max) {
        if (s == null) {
            return "";
        }
        String t = s.replace('\n', ' ').trim();
        return t.length() > max ? t.substring(0, max) : t;
    }
}
