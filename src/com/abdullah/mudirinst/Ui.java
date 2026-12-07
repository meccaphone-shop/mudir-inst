package com.abdullah.mudirinst;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** نفس شكل شاشات التطبيق: خلفية غامقة، كروت، خط Tajawal. */
final class Ui {
    static final int BG = -16777216;
    static final int S1 = -15198184;
    static final int S2 = -14211289;
    static final int TXT = -1;
    static final int MUTED = -6579301;
    static final int ACCENT = -12877066;
    static final int GREEN = -14498466;
    static final int RED = -1096636;
    static final int YELLOW = -1395960;

    private Ui() {
    }

    static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static Typeface regular(Context c) {
        try {
            return Typeface.createFromAsset(c.getAssets(), "Tajawal-Medium.ttf");
        } catch (Exception e) {
            return Typeface.DEFAULT;
        }
    }

    static Typeface bold(Context c) {
        try {
            return Typeface.createFromAsset(c.getAssets(), "Tajawal-Bold.ttf");
        } catch (Exception e) {
            return Typeface.DEFAULT_BOLD;
        }
    }

    static TextView tv(Context c, String text, int size, int color, boolean bold) {
        TextView v = new TextView(c);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setTypeface(bold ? bold(c) : regular(c));
        v.setTextDirection(4);
        return v;
    }

    static GradientDrawable box(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(1);
        l.setBackground(box(S1, dp(c, 16)));
        l.setPadding(dp(c, 16), dp(c, 16), dp(c, 16), dp(c, 16));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, dp(c, 12));
        l.setLayoutParams(p);
        return l;
    }

    static Button btn(Context c, String text, int bg, int fg) {
        Button b = new Button(c);
        b.setText(text);
        b.setTextColor(fg);
        b.setTextSize(16.0f);
        b.setTypeface(bold(c));
        b.setAllCaps(false);
        b.setBackground(box(bg, dp(c, 12)));
        b.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
        b.setStateListAnimator(null);
        return b;
    }
}
