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
 *
 * فلتر واتساب مبني على شكل العنوان والنص، مش على shortcut id (اللي واتساب مش بيحطه هنا):
 * عنوان باسم التطبيق نفسه = ترمي، ملخص عدد = ترمي، "Sending…" = ترمي،
 * عنوان محادثة جماعية (N messages): ~ = ترمي، والباقي = فردي وبيتبعت.
 * كل قرار بيتحسب في عدّاد، والمحتوى بيتقفل قبل ما يتكتب.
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

    /** عنوان باسم التطبيق نفسه = ملخص أو حالة، مش رسالة من حد. */
    static final String[] APP_NAMES = {
            "whatsapp", "whatsapp business", "whatsapp for business", "واتساب", "واتس اب", "واتساب بزنس"
    };

    /** بداية نص إشعار شغل جاري (إرسال/استقبال)، بالعربي والإنجليزي. */
    static final String[] SENDING_PREFIX = {
            "sending", "uploading", "downloading",
            "جارٍ الإرسال", "جاري الإرسال", "جاري الارسال", "جار الإرسال", "جار الارسال",
            "بيتم الإرسال", "بيتبعت", "جاري التحميل", "جارٍ التحميل"
    };

    /** ملخص عدد: "N messages from M chats" أو العربي. */
    private static final Pattern COUNT = Pattern.compile(
            "(?i)(\\d+\\s*(new\\s*)?(messages?|msg|رسائل|رسالة|رسايل)\\s*(from|من)\\s*\\d+"
                    + "|(from|من)\\s*\\d+\\s*(chats?|محادثات|دردشات))");

    /** عنوان محادثة جماعية: "اسم الجروب (N messages): ~ المرسل". */
    private static final Pattern GROUP_TITLE = Pattern.compile(
            "\\(\\s*\\d+\\s*(messages?|رسائل|رسالة|رسايل)[^)]{0,24}\\)\\s*:");

    /** عنوان رقم تليفون. */
    private static final Pattern PHONE = Pattern.compile("^[+]?[\\d\\s\\-()]{7,}$");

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
    static final AtomicInteger APP_NAME = new AtomicInteger();
    static final AtomicInteger COUNT_PHRASE = new AtomicInteger();
    static final AtomicInteger SENDING = new AtomicInteger();
    static final AtomicInteger BLOCKED = new AtomicInteger();
    static final AtomicInteger CODE_LIKE = new AtomicInteger();
    static final AtomicInteger WRITTEN = new AtomicInteger();
    static final AtomicInteger FAILED = new AtomicInteger();
    static volatile String lastError = "";
    static volatile String lastShortcut = "";
    static volatile String lastShape = "";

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
        } else if ("app_name".equals(reason)) {
            APP_NAME.incrementAndGet();
        } else if ("count_phrase".equals(reason)) {
            COUNT_PHRASE.incrementAndGet();
        } else if ("sending".equals(reason)) {
            SENDING.incrementAndGet();
        } else if ("blocked".equals(reason)) {
            BLOCKED.incrementAndGet();
        }
    }

    static boolean whatsapp(String pkg) {
        String p = pkg == null ? "" : pkg.toLowerCase(Locale.US);
        for (String w : WHATSAPP) {
            if (p.equals(w)) {
                return true;
            }
        }
        return false;
    }

    static boolean payment(String pkg) {
        String p = pkg == null ? "" : pkg.toLowerCase(Locale.US);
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

    /** باكدج داخلة الفلتر أصلًا (واتساب أو دفع)، ومن غير أي قراءة للمحتوى. */
    static boolean candidate(String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return false;
        }
        String p = pkg.toLowerCase(Locale.US);
        for (String n : NEVER) {
            if (p.contains(n)) {
                return false;
            }
        }
        return whatsapp(pkg) || payment(pkg);
    }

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

    /** شكل العنوان: app_name / group / phone / contact. */
    static String titleShape(String title) {
        String t = title == null ? "" : title.trim();
        String l = t.toLowerCase(Locale.US);
        for (String a : APP_NAMES) {
            if (l.equals(a)) {
                return "app_name";
            }
        }
        if (GROUP_TITLE.matcher(t).find()) {
            return "group";
        }
        if (PHONE.matcher(t).matches()) {
            return "phone";
        }
        return "contact";
    }

    /** شكل النص: count / sending / message. */
    static String textShape(String text) {
        String t = text == null ? "" : text.trim();
        if (COUNT.matcher(t).find()) {
            return "count";
        }
        String l = t.toLowerCase(Locale.US);
        for (String s : SENDING_PREFIX) {
            if (l.startsWith(s.toLowerCase(Locale.US))) {
                return "sending";
            }
        }
        return "message";
    }

    /**
     * سبب الترمي، أو null لو الإشعار داخل الفلتر.
     * الترتيب: باكدج مرفوضة، بعدها شكل العنوان، بعدها شكل النص.
     */
    static String dropReason(StatusBarNotification sbn, String pkg, String title, String text) {
        if (pkg == null || pkg.isEmpty()) {
            return "blocked";
        }
        String p = pkg.toLowerCase(Locale.US);
        for (String n : NEVER) {
            if (p.contains(n)) {
                return "blocked";
            }
        }
        if (whatsapp(pkg)) {
            String ts = titleShape(title);
            String xs = textShape(text);
            lastShape = ts + "/" + xs;
            if ("app_name".equals(ts)) {
                return "app_name";
            }
            if ("group".equals(ts)) {
                return "group";
            }
            if ("count".equals(xs)) {
                return "count_phrase";
            }
            if ("sending".equals(xs)) {
                return "sending";
            }
            return null;
        }
        if (payment(pkg)) {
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
            String sc = shortcut(sbn);
            lastShortcut = sc == null ? "null" : sc;
            long at = sbn != null && sbn.getPostTime() > 0L ? sbn.getPostTime() : System.currentTimeMillis();
            String id = Long.toString(at, 36) + "-" + rand();
            JSONObject payload = new JSONObject();
            payload.put("id", id);
            payload.put("pkg", pkg);
            payload.put("ts", at);
            /* حقول شكلية بس، عشان الفلتر يتظبط من بيانات حقيقية من غير ما نعيد بناء الحدث. */
            payload.put("sc", sc == null ? JSONObject.NULL : sc);
            payload.put("tagNull", sbn == null || sbn.getTag() == null);
            payload.put("titleShape", titleShape(title));
            payload.put("textShape", textShape(text));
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
            dropped.put("app_name", APP_NAME.get());
            dropped.put("count_phrase", COUNT_PHRASE.get());
            dropped.put("sending", SENDING.get());
            dropped.put("blocked", BLOCKED.get());
            dropped.put("code_like", CODE_LIKE.get());
            o.put("dropped", dropped);
            o.put("written", WRITTEN.get());
            o.put("failed", FAILED.get());
            o.put("lastShortcut", lastShortcut);
            o.put("lastShape", lastShape);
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
