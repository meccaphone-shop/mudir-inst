package com.abdullah.mudirinst;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;

/**
 * كود USSD على شريحة محددة بالسِمت، ورد الشبكة بيرجع زي ما هو.
 * مفيش أي رجوع للشريحة الافتراضية، ومفيش أي إجابة لقائمة من هنا: القائمة بترجع له وهو اللي يقرر.
 */
final class Ussd {
    private Ussd() {
    }

    static JSONObject send(Context context, JSONObject p) throws Exception {
        String code = p == null ? "" : p.optString("code").trim();
        if (code.isEmpty() || code.length() > 32) {
            throw new IllegalArgumentException("code_required: ابعت الكود نفسه في code");
        }
        if (p == null || !p.has("sim")) {
            throw new IllegalArgumentException("sim_required: حدد رقم الشريحة (1 أو 2)؛ مفيش شريحة افتراضية");
        }
        int sim = p.optInt("sim", 0);
        if (sim < 1 || sim > 4) {
            throw new IllegalArgumentException("sim_required: رقم الشريحة لازم يكون من 1 لـ 4");
        }
        int timeoutMs = p.optInt("timeoutMs", 25000);
        if (timeoutMs < 3000 || timeoutMs > 120000) {
            timeoutMs = 25000;
        }
        need(context, "android.permission.CALL_PHONE", "الاتصال");
        need(context, "android.permission.READ_PHONE_STATE", "حالة الهاتف");

        SubscriptionManager sm = (SubscriptionManager) context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE);
        if (sm == null) {
            throw new IllegalStateException("no_subscription_service");
        }
        List<SubscriptionInfo> subs = sm.getActiveSubscriptionInfoList();
        if (subs == null || subs.isEmpty()) {
            throw new IllegalStateException("no_sim: مفيش شرائح شغالة");
        }
        int wantSlot = sim - 1;
        SubscriptionInfo chosen = null;
        for (int i = 0; i < subs.size(); i++) {
            if (subs.get(i).getSimSlotIndex() == wantSlot) {
                chosen = subs.get(i);
                break;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException("no_sim_in_slot: مفيش شريحة في المكان " + sim);
        }
        int subId = chosen.getSubscriptionId();
        String operator = chosen.getCarrierName() == null ? "" : chosen.getCarrierName().toString();

        TelephonyManager base = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (base == null) {
            throw new IllegalStateException("no_telephony_service");
        }
        TelephonyManager tm = base.createForSubscriptionId(subId);

        final CountDownLatch latch = new CountDownLatch(1);
        final String[] reply = new String[1];
        final int[] failure = new int[]{Integer.MIN_VALUE};
        long started = System.currentTimeMillis();
        tm.sendUssdRequest(code, new TelephonyManager.UssdResponseCallback() {
            @Override
            public void onReceiveUssdResponse(TelephonyManager telephonyManager, String request, CharSequence response) {
                reply[0] = response == null ? "" : response.toString();
                latch.countDown();
            }

            @Override
            public void onReceiveUssdResponseFailed(TelephonyManager telephonyManager, String request, int failureCode) {
                failure[0] = failureCode;
                latch.countDown();
            }
        }, new Handler(Looper.getMainLooper()));

        boolean done = latch.await(timeoutMs, TimeUnit.MILLISECONDS);
        JSONObject o = new JSONObject();
        o.put("code", code);
        o.put("sim", sim);
        o.put("slot", wantSlot);
        o.put("subId", subId);
        o.put("operator", operator);
        o.put("elapsedMs", System.currentTimeMillis() - started);
        o.put("received", done);
        if (!done) {
            o.put("kind", "no_reply");
            o.put("needsChoice", false);
            SessLog.add(context, "USSD " + code + " على الشريحة " + sim + ": مفيش رد في الوقت");
            return o;
        }
        if (failure[0] != Integer.MIN_VALUE) {
            o.put("kind", "failed");
            o.put("failureCode", failure[0]);
            o.put("failureName", failureName(failure[0]));
            o.put("needsChoice", false);
            SessLog.add(context, "USSD " + code + " على الشريحة " + sim + ": فشل " + failureName(failure[0]));
            return o;
        }
        String text = reply[0] == null ? "" : reply[0];
        boolean menu = looksMenu(text);
        o.put("reply", text);
        o.put("kind", menu ? "menu" : "text");
        o.put("needsChoice", menu);
        SessLog.add(context, "USSD " + code + " على الشريحة " + sim + ": " + clip(text));
        return o;
    }

    private static void need(Context context, String perm, String label) {
        if (context.checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
            throw new IllegalStateException("permission_missing: " + label + " — فعّل الصلاحية من شاشة «الصلاحيات» في التطبيق");
        }
    }

    private static String failureName(int code) {
        if (code == TelephonyManager.USSD_RETURN_FAILURE) {
            return "USSD_RETURN_FAILURE";
        }
        if (code == TelephonyManager.USSD_ERROR_SERVICE_UNAVAIL) {
            return "USSD_ERROR_SERVICE_UNAVAIL";
        }
        /* USSD_ERROR_NOT_ALLOWED موجود في المنصة بس مش API عام، فبيرجع بالرقم زي أي كود تاني. */
        return "code_" + code;
    }

    /** تخمين بسيط: نص فيه سطور مرقّمة أو كلمة اختيار. مش حكم قاطع، والرد نفسه بيرجع كامل. */
    static boolean looksMenu(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        String t = s.replace('\r', '\n');
        if (t.matches("(?s).*\\n\\s*[1-9][\\.\\)\\-]\\s.*")) {
            return true;
        }
        if (t.matches("(?s).*\\s[1-9][\\.\\)]\\s.*")) {
            return true;
        }
        String l = t.toLowerCase(Locale.US);
        return l.contains("reply") || t.contains("اختر") || t.contains("الرد") || t.contains("للغة");
    }

    static String clip(String s) {
        if (s == null) {
            return "";
        }
        return s.length() > 140 ? s.substring(0, 140) : s;
    }
}
