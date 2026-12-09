package com.abdullah.mudirinst;

import android.content.Context;
import android.service.notification.StatusBarNotification;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import org.json.JSONObject;

/**
 * دفع الأحداث: إشعار مطابق للفلتر بيتقفل بمفتاح إنست ويتكتب في /ev/<devUid>/<eventId>.
 * كل الفلتر في الثوابت اللي تحت، وكل عدّاد هنا بيقول السبب بالظبط:
 * not_whatsapp / no_shortcut / other_shortcut / group / blocked / code_like / written.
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

    static final AtomicInteger SEEN = new AtomicInteger();
    static final AtomicInteger NOT_WHATSAPP = new AtomicInteger();
    static final AtomicInteger NO_SHORTCUT = new AtomicInteger();
    static final AtomicInteger OTHER_SHORTCUT = new AtomicInteger();
    static final AtomicInteger GROUP = new AtomicInteger();
    static final AtomicInteger BLOCKED = new AtomicInteger();
    static final AtomicInteger CODE_LIKE = new AtomicInteger();
    static final AtomicInteger WRITTEN = new AtomicInteger();
    static final AtomicInteger FAILED = new AtomicInteger();
    static volatile String lastError = "";
    static volatile String lastShortcut = "";

    static void seen() {
        SEEN.incrementAndGet();
    }

    static void drop(String reason) {
        if ("not_whatsapp".equals(reason)) {
            NOT_WHATSAPP.incrementAndGet();
        } else if ("no_shortcut".equals(reason)) {
            NO_SHORTCUT.incrementAndGet();
        } else if ("other_shortcut".equals(reason)) {
            OTHER_SHORTCUT.incrementAndGet();
        } else if ("group".equals(reason)) {
            GROUP.incrementAndGet();
        } else if ("blocked".equals(reason)) {
            BLOCKED.incrementAndGet();
        }
    }

    /** shortcut id بتاع الإشعار، أو null لو مش موجود. */
    static String shortcut(StatusBarNotification sbn) {
        try {
            if (sbn == null || sbn.getNotification() == null) {
                return null;
            }
            return sbn.getNotification().getShortcutId();
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * سبب الترمي، أو null لو الإشعار داخل الفلتر.
     * القرار على مستوى الباكدج والـ shortcut بس، من غير أي قراءة للمحتوى.
     */
    static String dropReason(StatusBarNotification sbn, String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return "blocked";
        }
        String p = pkg.toLowerCase(Locale.US);
        for (String n : NEVER) {
            if (p.contains(n)) {
                return "blocked";
            }
        }
        for (String w : WHATSAPP) {
            if (p.equals(w)) {
                String sc = shortcut(sbn);
                if (sc == null || sc.isEmpty()) {
                    return "no_shortcut";
                }
                if (sc.endsWith("@g.us")) {
                    return "group";
                }
                if (sc.endsWith("@s.whatsapp.net")) {
                    return null;
                }
                return "other_shortcut";
            }
        }
        boolean pay = false;
        for (String x : PAY_PKGS) {
            if (p.equals(x)) {
                pay = true;
                break;
            }
        }
        if (!pay) {
            for (String x : PAY_WORDS) {
                if (p.contains(x)) {
                    pay = true;
                    break;
                }
            }
        }
        if (pay) {
            if (!PAY_OVERRIDES_BLOCK && Extras.blocked(pkg)) {
                return "blocked";
            }
            return null;
        }
        return "not_whatsapp";
    }

    /** يبني الحدث ويقفله ويكتبه، وبعدين ينضّف الأقدم. أي فشل بيتسجل من غير محتوى. */
    static void push(Context context, StatusBarNotification sbn, String pkg, String title, String text) {
        try {
            if (!Pair.keyMode(context)) {
                return;
            }
            String all = (title == null ? "" : title) + " " + (text == null ? "" : text);
            if (SECRET.matcher(all).find()) {
                CODE_LIKE.incrementAndGet();
                return;
            }
            if (!PAY_OVERRIDES_BLOCK && Extras.blocked(pkg)) {
                BLOCKED.incrementAndGet();
                return;
            }
            String sc = shortcut(sbn);
            lastShortcut = sc == null ? "null" : sc;
            long at = sbn != null && sbn.getPostTime() > 0L ? sbn.getPostTime() : System.currentTimeMillis();
            String id = Long.toString(at, 36) + "-" + rand();
            JSONObject payload = new JSONObject();
            payload.put("id", id);
            payload.put("pkg", pkg);
            payload.put("ts", at);
            /* الـ shortcut id جوّه المقفول: هو اللي بيوضّح ليه الإشعار دخل ولا اترمى. */
            payload.put("sc", sc == null ? JSONObject.NULL : sc);
            payload.put("title", cut(title, 200));
            payload.put("text", cut(text, 600));
            JSONObject env = Crypto.seal(Pair.ownerPub(context), payload.toString());
            env.put("m", "key");
            JSONObject record = new JSONObject();
            /* الوقت في الواضح عشان القاعدة تقدر ترتّب عليه (indexOn)، والمحتوى جوّه المقفول. */
            record.put("at", at);
            record.put("enc", env);
            Net.put(context, "/ev/" + Auth.uid(context) + "/" + id, record.toString());
            WRITTEN.incrementAndGet();
            trim(context);
        } catch (Throwable t) {
            FAILED.incrementAndGet();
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
            o.put("seen", SEEN.get());
            JSONObject dropped = new JSONObject();
            dropped.put("not_whatsapp", NOT_WHATSAPP.get());
            dropped.put("no_shortcut", NO_SHORTCUT.get());
            dropped.put("other_shortcut", OTHER_SHORTCUT.get());
            dropped.put("group", GROUP.get());
            dropped.put("blocked", BLOCKED.get());
            dropped.put("code_like", CODE_LIKE.get());
            o.put("dropped", dropped);
            o.put("written", WRITTEN.get());
            o.put("failed", FAILED.get());
            o.put("lastShortcut", lastShortcut);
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
