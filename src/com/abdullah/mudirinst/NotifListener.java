package com.abdullah.mudirinst;

import android.app.Notification;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.ArrayDeque;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONObject;

/** بيسمع إشعارات التليفون، بيسجّلها في الذاكرة بس، وبيسيب الحاجات الحساسة بره. */
public class NotifListener extends NotificationListenerService {
    private static final int MAX = 120;
    private static final ArrayDeque<JSONObject> recent = new ArrayDeque<JSONObject>();
    static volatile boolean connected = false;
    static volatile long lastAt = 0L;

    @Override
    public void onListenerConnected() {
        connected = true;
        SessLog.add(this, "سماع الإشعارات اتوصل");
    }

    @Override
    public void onListenerDisconnected() {
        connected = false;
        SessLog.add(this, "سماع الإشعارات اتقطع");
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) {
            return;
        }
        try {
            String pkg = sbn.getPackageName();
            if (pkg == null || pkg.equals(getPackageName())) {
                return;
            }
            Notification n = sbn.getNotification();
            if (n == null || n.extras == null) {
                return;
            }
            /* الحدث بيتقرر على مستوى الباكدج قبل أي حاجة، عشان باكدجات الدفع المسموحة
               في فلتر الأحداث ما تتوقفش على قايمة الحجب العامة. */
            Events.seen();
            boolean candidate = Events.candidate(pkg);
            boolean blocked = Extras.blocked(pkg);
            if (!candidate && blocked) {
                Events.drop("blocked");
                return;
            }
            String title = str(n.extras.getCharSequence(Notification.EXTRA_TITLE));
            String text = str(n.extras.getCharSequence(Notification.EXTRA_TEXT));
            /* شكل العنوان والنص هو اللي بيفرّق الفردي عن الملخص والجروب، مش الـ shortcut id. */
            String reason = candidate ? Events.dropReason(sbn, pkg, title, text) : "not_whatsapp";
            boolean event = candidate && reason == null;
            if (!event) {
                Events.drop(reason);
            }
            if (event) {
                final String fp = pkg;
                final String ft = title;
                final String fx = text;
                final StatusBarNotification fs = sbn;
                final NotifListener fc = this;
                /* الشبكة مش على خيط المستمع: الكتابة في القاعدة بتحصل في الخلفية. */
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Events.push(fc, fs, fp, ft, fx);
                    }
                }).start();
            }
            if (blocked || (title.isEmpty() && text.isEmpty())) {
                return;
            }
            JSONObject o = new JSONObject();
            o.put("pkg", pkg);
            o.put("app", label(pkg));
            o.put("title", cut(title, 300));
            o.put("text", cut(text, 800));
            o.put("at", sbn.getPostTime());
            o.put("key", sbn.getKey());
            synchronized (recent) {
                recent.addLast(o);
                while (recent.size() > MAX) {
                    recent.removeFirst();
                }
            }
            lastAt = System.currentTimeMillis();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
    }

    /** الأحدث الأول. */
    static JSONArray snapshot(long since, String pkg, int limit) {
        JSONArray out = new JSONArray();
        synchronized (recent) {
            Iterator<JSONObject> it = recent.descendingIterator();
            while (it.hasNext() && out.length() < limit) {
                JSONObject o = it.next();
                if (o == null) {
                    continue;
                }
                if (since > 0L && o.optLong("at", 0L) < since) {
                    break;
                }
                if (!pkg.isEmpty() && !pkg.equals(o.optString("pkg"))) {
                    continue;
                }
                out.put(o);
            }
        }
        return out;
    }

    static int size() {
        synchronized (recent) {
            return recent.size();
        }
    }

    private String label(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
            return String.valueOf(pm.getApplicationLabel(ai));
        } catch (Throwable t) {
            return pkg;
        }
    }

    private static String str(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    private static String cut(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}
