package com.abdullah.mudirinst;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/** مسارات آمنة للأزرار: أي شاشة أو نافذة أو رسالة تفشل ما توقّعش التطبيق. */
final class Safe {
    private Safe() {
    }

    static void toast(Context c, String msg) {
        try {
            Toast.makeText(c, msg, Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
        }
    }

    /** بيفتح Intent، وبيرجع false لو فشل بدل ما يرمي استثناء. */
    static boolean open(Context c, Intent intent) {
        if (c == null || intent == null) {
            return false;
        }
        try {
            if (!(c instanceof Activity)) {
                intent.addFlags(268435456);
            }
            c.startActivity(intent);
            return true;
        } catch (Throwable e) {
            SessLog.add(c, "فتح شاشة فشل: " + intent.getAction() + " " + e);
            return false;
        }
    }

    /** إعدادات النظام: بيجرب بالرابط، وبعدها من غير رابط، وبعدها صفحة التطبيق. */
    static boolean settings(Context c, String action, Uri data, String failMsg) {
        if (c == null) {
            return false;
        }
        if (action != null) {
            Intent withData = new Intent(action);
            if (data != null) {
                withData.setData(data);
            }
            if (open(c, withData)) {
                return true;
            }
            if (data != null && open(c, new Intent(action))) {
                return true;
            }
        }
        if (open(c, new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + c.getPackageName())))) {
            return true;
        }
        toast(c, failMsg == null ? "تعذر فتح الإعدادات، افتحها بإيدك من إعدادات الهاتف" : failMsg);
        return false;
    }

    static boolean canDialog(Context c) {
        if (!(c instanceof Activity)) {
            return false;
        }
        Activity a = (Activity) c;
        try {
            return !a.isFinishing() && !a.isDestroyed();
        } catch (Throwable e) {
            return false;
        }
    }

    static void dialog(Context c, String title, String body) {
        if (!canDialog(c)) {
            toast(c, title);
            return;
        }
        try {
            new AlertDialog.Builder(c)
                    .setTitle(title)
                    .setMessage(body)
                    .setPositiveButton("تمام", (DialogInterface.OnClickListener) null)
                    .show();
        } catch (Throwable e) {
            SessLog.add(c, "نافذة فشلت: " + e);
            toast(c, title);
        }
    }
}
