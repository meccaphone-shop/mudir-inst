package com.abdullah.mudirinst;

import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class Sess {
    static final long LEN = 600000;
    static volatile Host act = null;
    static volatile long until = 0;
    static volatile String why = "";

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public interface Host {
        JSONObject exec(String str, JSONObject jSONObject) throws Exception;

        void finishSession();
    }

    Sess() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean active() {
        return until > System.currentTimeMillis() && act != null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void start() {
        why = "";
        until = System.currentTimeMillis() + LEN;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void end() {
        end("");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void end(String str) {
        if (str == null) {
            str = "";
        }
        why = str;
        until = 0L;
        Host host = act;
        if (host != null) {
            host.finishSession();
        }
    }
}
