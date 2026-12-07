package com.abdullah.mudirinst;

import android.content.Context;
import java.util.HashSet;
import java.util.Set;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class UiSess {
    static final long IDLE = 300000;
    static final long LEN = 600000;
    static final Set<String> extra = new HashSet();
    static volatile String label = "";
    static volatile long lastAct;
    static volatile String pkg;
    static volatile long until;

    UiSess() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean active() {
        return pkg != null && until > System.currentTimeMillis();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean allowed(String str) {
        return str != null && (str.equals(pkg) || extra.contains(str));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void touch() {
        lastAct = System.currentTimeMillis();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void start(Context context, String str, String str2) {
        SessLog.init(context);
        extra.clear();
        pkg = str;
        label = str2;
        until = System.currentTimeMillis() + LEN;
        touch();
        SessLog.add("بدأت جلسة تحكم في " + str2);
        AppBubble.show(context.getApplicationContext());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void end() {
        end("");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized void end(String str) {
        String str2;
        synchronized (UiSess.class) {
            if (pkg == null) {
                AppBubble.hide();
                return;
            }
            String str3 = label;
            pkg = null;
            until = 0L;
            extra.clear();
            StringBuilder sb = new StringBuilder("انتهت جلسة ");
            sb.append(str3);
            if (str != null && !str.isEmpty()) {
                str2 = " (" + str + ")";
                sb.append(str2);
                SessLog.add(sb.toString());
                AppBubble.hide();
            }
            str2 = "";
            sb.append(str2);
            SessLog.add(sb.toString());
            AppBubble.hide();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void action(String str, boolean z, String str2) {
        String str3;
        if (str2 == null) {
            str2 = "";
        }
        if (str2.length() > 80) {
            str2 = str2.substring(0, 80);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        if (z) {
            str3 = " نجح";
        } else {
            str3 = " فشل: " + str2;
        }
        sb.append(str3);
        SessLog.add(sb.toString());
    }
}
