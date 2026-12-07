package com.abdullah.mudirinst;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.abdullah.mudirinst.Sess;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;
import org.json.JSONTokener;

/* loaded from: classes.dex */
public class BrowserActivity extends Activity implements Sess.Host {
    Typeface bold;
    volatile CountDownLatch loadLatch;
    TextView logView;
    Typeface regular;
    TextView timerView;
    TextView urlView;
    WebView web;
    Handler h = new Handler(Looper.getMainLooper());
    final Runnable tick = new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity.2
        @Override // java.lang.Runnable
        public void run() {
            long currentTimeMillis = Sess.until - System.currentTimeMillis();
            if (Sess.until == 0) {
                BrowserActivity.this.timerView.setText("لا توجد جلسة");
            } else {
                if (currentTimeMillis <= 0) {
                    Sess.end();
                    return;
                }
                BrowserActivity.this.timerView.setText("الجلسة تنتهي بعد " + (currentTimeMillis / 60000) + ":" + String.format("%02d", Long.valueOf((currentTimeMillis / 1000) % 60)));
            }
            BrowserActivity.this.h.postDelayed(this, 1000L);
        }
    };

    int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (FloatBrowser.canShow(this)) {
            FloatBrowser.ensure(getApplicationContext());
            final String stringExtra = getIntent().getStringExtra("id");
            if (stringExtra != null) {
                final Context applicationContext = getApplicationContext();
                new Thread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda10
                    @Override // java.lang.Runnable
                    public final void run() {
                        BrowserActivity.lambda$onCreate$1(applicationContext, stringExtra);
                    }
                }).start();
            }
            finish();
            return;
        }
        getWindow().addFlags(128);
        this.regular = Typeface.createFromAsset(getAssets(), "Tajawal-Medium.ttf");
        this.bold = Typeface.createFromAsset(getAssets(), "Tajawal-Bold.ttf");
        getWindow().setStatusBarColor(-16777216);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-16777216);
        linearLayout.setLayoutDirection(1);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(dp(12), dp(8), dp(12), dp(8));
        linearLayout2.setBackgroundColor(-15198184);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        TextView textView = new TextView(this);
        textView.setText("إنست يتحكم في المتصفح");
        textView.setTextColor(-1);
        textView.setTextSize(16.0f);
        textView.setTypeface(this.bold);
        TextView textView2 = new TextView(this);
        this.urlView = textView2;
        textView2.setTextColor(-6579301);
        this.urlView.setTextSize(12.0f);
        this.urlView.setTypeface(this.regular);
        this.urlView.setSingleLine(true);
        this.urlView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        TextView textView3 = new TextView(this);
        this.timerView = textView3;
        textView3.setTextColor(-1395960);
        this.timerView.setTextSize(12.0f);
        this.timerView.setTypeface(this.regular);
        linearLayout3.addView(textView);
        linearLayout3.addView(this.urlView);
        linearLayout3.addView(this.timerView);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button button = new Button(this);
        button.setText("إيقاف");
        button.setTextColor(-1);
        button.setTextSize(16.0f);
        button.setTypeface(this.bold);
        button.setAllCaps(false);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-1096636);
        gradientDrawable.setCornerRadius(dp(12));
        button.setBackground(gradientDrawable);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Sess.end();
            }
        });
        linearLayout2.addView(button, new LinearLayout.LayoutParams(dp(88), dp(44)));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        TextView textView4 = new TextView(this);
        this.logView = textView4;
        textView4.setTextColor(-14498466);
        this.logView.setTextSize(12.0f);
        this.logView.setTypeface(this.regular);
        this.logView.setBackgroundColor(-14737633);
        this.logView.setPadding(dp(12), dp(4), dp(12), dp(4));
        this.logView.setText("بانتظار الأوامر...");
        linearLayout.addView(this.logView, new LinearLayout.LayoutParams(-1, -2));
        WebView webView = new WebView(this);
        this.web = webView;
        webView.setLayerType(1, null);
        WebSettings settings = this.web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMixedContentMode(2);
        settings.setSupportMultipleWindows(false);
        this.web.setWebViewClient(new WebViewClient() { // from class: com.abdullah.mudirinst.BrowserActivity.1
            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView2, WebResourceRequest webResourceRequest) {
                return !Browser.urlAllowed(webResourceRequest.getUrl().toString());
            }

            @Override // android.webkit.WebViewClient
            public WebResourceResponse shouldInterceptRequest(WebView webView2, WebResourceRequest webResourceRequest) {
                if (Browser.urlAllowed(webResourceRequest.getUrl().toString()) || "data".equalsIgnoreCase(webResourceRequest.getUrl().getScheme()) || "about".equalsIgnoreCase(webResourceRequest.getUrl().getScheme()) || "blob".equalsIgnoreCase(webResourceRequest.getUrl().getScheme())) {
                    return null;
                }
                return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
            }

            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView webView2, String str) {
                BrowserActivity.this.urlView.setText(str);
                CountDownLatch countDownLatch = BrowserActivity.this.loadLatch;
                if (countDownLatch != null) {
                    countDownLatch.countDown();
                }
            }
        });
        linearLayout.addView(this.web, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        setContentView(linearLayout);
        handle(getIntent());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$onCreate$1(final Context context, String str) {
        final String approveOpen = Browser.approveOpen(context, str);
        if (approveOpen != null) {
            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    Toast.makeText(context, approveOpen, 1).show();
                }
            });
        }
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handle(intent);
    }

    void handle(Intent intent) {
        final String stringExtra = intent.getStringExtra("id");
        if (stringExtra == null) {
            return;
        }
        intent.removeExtra("id");
        new Thread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                BrowserActivity.this.m4lambda$handle$4$comabdullahmudirinstBrowserActivity(stringExtra);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$handle$4$com-abdullah-mudirinst-BrowserActivity, reason: not valid java name */
    public /* synthetic */ void m4lambda$handle$4$comabdullahmudirinstBrowserActivity(String str) {
        final String approveOpen = Browser.approveOpen(getApplicationContext(), str);
        this.h.post(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                BrowserActivity.this.m3lambda$handle$3$comabdullahmudirinstBrowserActivity(approveOpen);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$handle$3$com-abdullah-mudirinst-BrowserActivity, reason: not valid java name */
    public /* synthetic */ void m3lambda$handle$3$comabdullahmudirinstBrowserActivity(String str) {
        if (str != null) {
            Toast.makeText(this, str, 1).show();
            if (Sess.active()) {
                return;
            }
            finish();
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (isFinishing()) {
            return;
        }
        Sess.act = this;
        this.h.removeCallbacks(this.tick);
        this.h.post(this.tick);
    }

    @Override // com.abdullah.mudirinst.Sess.Host
    public void finishSession() {
        runOnUiThread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda12
            @Override // java.lang.Runnable
            public final void run() {
                BrowserActivity.this.finishSessionUi();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void finishSessionUi() {
        try {
            this.web.loadUrl("about:blank");
            this.web.clearHistory();
        } catch (Exception unused) {
        }
        Sess.act = null;
        finish();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (Sess.act == this) {
            Sess.act = null;
            Sess.until = 0L;
        }
        this.h.removeCallbacksAndMessages(null);
        try {
            this.web.destroy();
        } catch (Exception unused) {
        }
        super.onDestroy();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        moveTaskToBack(true);
    }

    void log(String str) {
        this.logView.setText(str);
    }

    String jsAsset(String str) throws IOException {
        return Api.read(getAssets().open("js/" + str));
    }

    String evalJs(String str, JSONObject jSONObject) throws Exception {
        final String replace = jsAsset(str).replace("PARAMS", jSONObject == null ? "{}" : jSONObject.toString());
        final String[] strArr = new String[1];
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        runOnUiThread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                BrowserActivity.this.m0lambda$evalJs$6$comabdullahmudirinstBrowserActivity(replace, strArr, countDownLatch);
            }
        });
        if (!countDownLatch.await(20L, TimeUnit.SECONDS)) {
            throw new IOException("js timeout");
        }
        String str2 = strArr[0];
        if (str2 == null) {
            str2 = "null";
        }
        Object nextValue = new JSONTokener(str2).nextValue();
        if (!(nextValue instanceof String)) {
            throw new IOException("bad js result");
        }
        return (String) nextValue;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$evalJs$5(String[] strArr, CountDownLatch countDownLatch, String str) {
        strArr[0] = str;
        countDownLatch.countDown();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$evalJs$6$com-abdullah-mudirinst-BrowserActivity, reason: not valid java name */
    public /* synthetic */ void m0lambda$evalJs$6$comabdullahmudirinstBrowserActivity(String str, final String[] strArr, final CountDownLatch countDownLatch) {
        this.web.evaluateJavascript(str, new ValueCallback() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda7
            @Override // android.webkit.ValueCallback
            public final void onReceiveValue(Object obj) {
                BrowserActivity.lambda$evalJs$5(strArr, countDownLatch, (String) obj);
            }
        });
    }

    JSONObject open(final String str) throws Exception {
        if (!Browser.urlAllowed(str)) {
            throw new IllegalArgumentException("https only (http allowed only for private LAN addresses)");
        }
        CountDownLatch countDownLatch = new CountDownLatch(1);
        this.loadLatch = countDownLatch;
        runOnUiThread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                BrowserActivity.this.m5lambda$open$7$comabdullahmudirinstBrowserActivity(str);
            }
        });
        boolean await = countDownLatch.await(25L, TimeUnit.SECONDS);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("loaded", await);
        final String[] strArr = new String[2];
        final CountDownLatch countDownLatch2 = new CountDownLatch(1);
        runOnUiThread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                BrowserActivity.this.m6lambda$open$8$comabdullahmudirinstBrowserActivity(strArr, countDownLatch2);
            }
        });
        countDownLatch2.await(5L, TimeUnit.SECONDS);
        jSONObject.put("url", strArr[0]);
        jSONObject.put("title", strArr[1]);
        return jSONObject;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$open$7$com-abdullah-mudirinst-BrowserActivity, reason: not valid java name */
    public /* synthetic */ void m5lambda$open$7$comabdullahmudirinstBrowserActivity(String str) {
        log("فتح: " + str);
        this.web.loadUrl(str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$open$8$com-abdullah-mudirinst-BrowserActivity, reason: not valid java name */
    public /* synthetic */ void m6lambda$open$8$comabdullahmudirinstBrowserActivity(String[] strArr, CountDownLatch countDownLatch) {
        strArr[0] = this.web.getUrl();
        strArr[1] = this.web.getTitle();
        countDownLatch.countDown();
    }

    void settle() {
        try {
            Thread.sleep(1500L);
        } catch (InterruptedException unused) {
        }
    }

    JSONObject screenshot() throws Exception {
        final String[] strArr = new String[1];
        final int[] iArr = new int[2];
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        runOnUiThread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                BrowserActivity.this.m7lambda$screenshot$9$comabdullahmudirinstBrowserActivity(strArr, iArr, countDownLatch);
            }
        });
        countDownLatch.await(10L, TimeUnit.SECONDS);
        JSONObject jSONObject = new JSONObject();
        if (strArr[0] == null) {
            throw new IOException("screenshot failed");
        }
        jSONObject.put("format", "jpeg_base64");
        jSONObject.put("width", iArr[0]);
        jSONObject.put("height", iArr[1]);
        jSONObject.put("image", strArr[0]);
        return jSONObject;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$screenshot$9$com-abdullah-mudirinst-BrowserActivity, reason: not valid java name */
    public /* synthetic */ void m7lambda$screenshot$9$comabdullahmudirinstBrowserActivity(String[] strArr, int[] iArr, CountDownLatch countDownLatch) {
        ByteArrayOutputStream byteArrayOutputStream;
        try {
            int width = this.web.getWidth();
            int height = this.web.getHeight();
            Bitmap createBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            this.web.draw(new Canvas(createBitmap));
            int min = Math.min(540, width);
            int i = (height * min) / width;
            Bitmap createScaledBitmap = Bitmap.createScaledBitmap(createBitmap, min, i, true);
            int i2 = 60;
            do {
                byteArrayOutputStream = new ByteArrayOutputStream();
                createScaledBitmap.compress(Bitmap.CompressFormat.JPEG, i2, byteArrayOutputStream);
                i2 -= 15;
                if (byteArrayOutputStream.size() <= 150000) {
                    break;
                }
            } while (i2 > 10);
            strArr[0] = Base64.encodeToString(byteArrayOutputStream.toByteArray(), 2);
            iArr[0] = min;
            iArr[1] = i;
        } catch (Throwable unused) {
            strArr[0] = null;
        }
        countDownLatch.countDown();
    }

    @Override // com.abdullah.mudirinst.Sess.Host
    public JSONObject exec(final String str, JSONObject jSONObject) throws Exception {
        runOnUiThread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                BrowserActivity.this.m1lambda$exec$10$comabdullahmudirinstBrowserActivity(str);
            }
        });
        if ("browser_save_login".equals(str)) {
            return saveLogin();
        }
        str.hashCode();
        char c = 65535;
        switch (str.hashCode()) {
            case -1519495759:
                if (str.equals("browser_click")) {
                    c = 0;
                    break;
                }
                break;
            case -466245923:
                if (str.equals("browser_screenshot")) {
                    c = 1;
                    break;
                }
                break;
            case -289473756:
                if (str.equals("browser_fill_login")) {
                    c = 2;
                    break;
                }
                break;
            case 590306244:
                if (str.equals("browser_scroll")) {
                    c = 3;
                    break;
                }
                break;
            case 1752058782:
                if (str.equals("browser_back")) {
                    c = 4;
                    break;
                }
                break;
            case 1752460545:
                if (str.equals("browser_open")) {
                    c = 5;
                    break;
                }
                break;
            case 1752539213:
                if (str.equals("browser_read")) {
                    c = 6;
                    break;
                }
                break;
            case 1752618481:
                if (str.equals("browser_type")) {
                    c = 7;
                    break;
                }
                break;
        }
        switch (c) {
            case 0:
                JSONObject jSONObject2 = new JSONObject(evalJs("click.js", jSONObject));
                settle();
                return jSONObject2;
            case 1:
                return screenshot();
            case 2:
                return fillSavedLogin(jSONObject);
            case 3:
                return new JSONObject(evalJs("scroll.js", jSONObject));
            case 4:
                runOnUiThread(new Runnable() { // from class: com.abdullah.mudirinst.BrowserActivity$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        BrowserActivity.this.m2lambda$exec$11$comabdullahmudirinstBrowserActivity();
                    }
                });
                settle();
                JSONObject jSONObject3 = new JSONObject();
                jSONObject3.put("ok", true);
                return jSONObject3;
            case 5:
                return open(jSONObject.optString("url"));
            case 6:
                return new JSONObject(evalJs("read.js", jSONObject));
            case 7:
                JSONObject jSONObject4 = new JSONObject(evalJs("type.js", jSONObject));
                if (jSONObject.optBoolean("submit")) {
                    settle();
                }
                return jSONObject4;
            default:
                throw new IllegalArgumentException("unsupported");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$exec$10$com-abdullah-mudirinst-BrowserActivity, reason: not valid java name */
    public /* synthetic */ void m1lambda$exec$10$comabdullahmudirinstBrowserActivity(String str) {
        log("تنفيذ: " + Collector.label(str));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$exec$11$com-abdullah-mudirinst-BrowserActivity, reason: not valid java name */
    public /* synthetic */ void m2lambda$exec$11$comabdullahmudirinstBrowserActivity() {
        if (this.web.canGoBack()) {
            this.web.goBack();
        }
    }

    JSONObject fillSavedLogin(JSONObject p) throws Exception {
        JSONObject out = new JSONObject();
        String cur = this.web == null ? null : this.web.getUrl();
        String origin = LoginStore.origin(cur == null ? "" : cur);
        if (origin == null) {
            out.put("filled", false);
            out.put("reason", "site_not_allowed");
            return out;
        }
        JSONObject saved = LoginStore.open(this, origin);
        if (saved == null) {
            out.put("filled", false);
            out.put("reason", "no_saved_login_for_this_site");
            out.put("site", origin);
            return out;
        }
        JSONObject params = new JSONObject();
        params.put("origin", origin);
        params.put("u", saved.optString("u"));
        params.put("p", saved.optString("p"));
        params.put("submit", p == null || p.optBoolean("submit", true));
        JSONObject res = new JSONObject(evalJs("fill.js", params));
        if (res.optBoolean("submitted")) {
            settle();
        }
        res.put("site", origin);
        return res;
    }

    JSONObject saveLogin() throws Exception {
        JSONObject out = new JSONObject();
        String cur = this.web == null ? null : this.web.getUrl();
        String origin = LoginStore.origin(cur == null ? "" : cur);
        if (origin == null) {
            out.put("saved", false);
            out.put("reason", "site_not_allowed");
            return out;
        }
        JSONObject params = new JSONObject();
        params.put("origin", origin);
        JSONObject grabbed = new JSONObject(evalJs("grab.js", params));
        if (grabbed.has("error")) {
            out.put("saved", false);
            out.put("reason", "no_filled_password_field");
            out.put("site", origin);
            return out;
        }
        LoginStore.save(this, origin, grabbed.optString("u"), grabbed.optString("p"));
        out.put("saved", true);
        out.put("site", origin);
        out.put("user_field", grabbed.optString("u").length() > 0);
        return out;
    }
}
