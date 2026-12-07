package com.abdullah.mudirinst;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.net.URLEncoder;

/** شاشة الربط: كود ٦ أرقام + لصق مفتاح إنست العام والموافقة. */
public class PairActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private TextView msgView;
    private TextView codeView;
    private TextView hint;
    private TextView countdown;
    private Button fresh;
    private Button copy;
    private Button approve;
    private EditText keyInput;

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Api.init(this);
        getWindow().setStatusBarColor(Color.BLACK);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setLayoutDirection(1);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(Ui.dp(this, 16), Ui.dp(this, 32), Ui.dp(this, 16), Ui.dp(this, 32));
        scroll.addView(root);
        setContentView(scroll);

        root.addView(Ui.tv(this, "ربط الجهاز", 24, Ui.TXT, true));
        TextView sub = Ui.tv(this, "الكود بيتفتح ١٠ دقايق وباستخدام واحد", 14, Ui.MUTED, false);
        sub.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 20));
        root.addView(sub);

        LinearLayout card = Ui.card(this);
        card.addView(Ui.tv(this, "رسالة جاهزة تبعتها لإنست على واتساب", 14, Ui.MUTED, false));
        this.msgView = Ui.tv(this, "", 13, Ui.TXT, false);
        this.msgView.setTextIsSelectable(true);
        this.msgView.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 10));
        card.addView(this.msgView);
        LinearLayout msgRow = new LinearLayout(this);
        msgRow.setOrientation(0);
        this.copy = Ui.btn(this, "انسخ الرسالة", Ui.S2, Ui.TXT);
        msgRow.addView(this.copy, new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1f));
        Button wa = Ui.btn(this, "واتساب", Ui.S1, Ui.TXT);
        LinearLayout.LayoutParams waLp = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1f);
        waLp.setMargins(Ui.dp(this, 8), 0, 0, 0);
        msgRow.addView(wa, waLp);
        card.addView(msgRow);
        this.codeView = Ui.tv(this, "------", 44, Ui.ACCENT, true);
        this.codeView.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 4));
        card.addView(this.codeView);
        this.countdown = Ui.tv(this, "", 14, Ui.MUTED, false);
        card.addView(this.countdown);
        this.hint = Ui.tv(this, "لو الرسالة مش ظاهرة، ابعت: اربط ------", 15, Ui.TXT, false);
        this.hint.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        card.addView(this.hint);
        root.addView(card);

        LinearLayout keyCard = Ui.card(this);
        keyCard.addView(Ui.tv(this, "مفتاح إنست", 16, Ui.TXT, true));
        TextView keyNote = Ui.tv(this, "الخانة دي اختيارية. لو عندك مفتاح إنست بيبدأ بـ MRKEY- الصقه ووافق. ولو مفيش، سيبها فاضية واضغط موافقة، والربط هيكمل بالرمز اللي في الرسالة.", 13, Ui.MUTED, false);
        keyNote.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 10));
        keyCard.addView(keyNote);
        this.keyInput = new EditText(this);
        this.keyInput.setHint("MRKEY-...");
        this.keyInput.setTextColor(Ui.TXT);
        this.keyInput.setHintTextColor(Ui.MUTED);
        this.keyInput.setTextSize(13.0f);
        this.keyInput.setBackground(Ui.box(Ui.S1, 10));
        this.keyInput.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        this.keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        this.keyInput.setMinLines(2);
        keyCard.addView(this.keyInput);
        LinearLayout keyRow = new LinearLayout(this);
        keyRow.setOrientation(0);
        Button paste = Ui.btn(this, "الصق", Ui.S2, Ui.TXT);
        keyRow.addView(paste, new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1f));
        this.approve = Ui.btn(this, "موافقة", Ui.ACCENT, Ui.TXT);
        LinearLayout.LayoutParams apLp = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1f);
        apLp.setMargins(Ui.dp(this, 8), 0, 0, 0);
        keyRow.addView(this.approve, apLp);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 44));
        rowLp.setMargins(0, Ui.dp(this, 10), 0, 0);
        keyCard.addView(keyRow, rowLp);
        root.addView(keyCard);

        this.fresh = Ui.btn(this, "كود جديد", Ui.S1, Ui.TXT);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        lp.setMargins(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        root.addView(this.fresh, lp);

        this.copy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyMessage();
            }
        });
        wa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openWhatsapp();
            }
        });
        paste.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pasteKey();
            }
        });
        this.approve.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkAndApprove();
            }
        });
        this.fresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                makeCode();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Pair.linked(this)) {
            String code = Pair.code(this);
            if (code.isEmpty() || !Pair.codeLive(this)) {
                makeCode();
            } else {
                render();
            }
        } else {
            render();
        }
    }

    private void makeCode() {
        this.fresh.setEnabled(false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String error = null;
                try {
                    Pair.newCode(PairActivity.this);
                } catch (Exception e) {
                    error = e.getMessage();
                }
                final String message = error;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        fresh.setEnabled(true);
                        render();
                        if (message != null) {
                            Toast.makeText(PairActivity.this, "تعذر إنشاء كود: " + message, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        }).start();
    }

    private void render() {
        if (Pair.linked(this)) {
            this.msgView.setText("");
            this.codeView.setText("مربوط");
            this.codeView.setTextColor(Ui.GREEN);
            this.countdown.setText("");
            this.hint.setText(Pair.keyMode(this)
                    ? "مربوط بمفتاح إنست (بصمة " + Pair.keyFp(this) + ")"
                    : "مربوط بالكود (بصمة الجهاز " + Pair.keyFp(this) + ")");
            this.copy.setVisibility(View.GONE);
            this.approve.setEnabled(false);
            this.keyInput.setEnabled(false);
            this.fresh.setText("فتح أجهزتك");
            this.fresh.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Safe.open(PairActivity.this, new Intent(PairActivity.this, DevicesActivity.class));
                    finish();
                }
            });
            return;
        }
        this.msgView.setText(Pair.msg(this));
        this.codeView.setTextColor(Ui.ACCENT);
        String code = Pair.code(this);
        if (code.isEmpty()) {
            this.codeView.setText("------");
            this.hint.setText("اضغط «كود جديد» لعمل كود ربط.");
            this.countdown.setText("");
            return;
        }
        this.codeView.setText(code);
        long left = Pair.codeAt(this) + Pair.TTL - System.currentTimeMillis();
        if (left <= 0) {
            this.countdown.setText("الكود خلص — اعمل كود جديد");
            this.countdown.setTextColor(Ui.RED);
        } else {
            this.countdown.setText("باقي " + (left / 60000) + ":" + String.format("%02d", (left / 1000) % 60));
            this.countdown.setTextColor(Ui.MUTED);
        }
    }

    private void copyMessage() {
        if (Pair.code(this).isEmpty()) {
            makeCode();
            Safe.toast(this, "بنعمل كود ربط، اضغط نسخ تاني بعد لحظة");
            return;
        }
        final String text = Pair.msg(this);
        final String error = writeClipboard(text);
        if (error == null) {
            Toast.makeText(this, "اتنسخت الرسالة كاملة (" + text.length() + " حرف)", Toast.LENGTH_SHORT).show();
            SessLog.add(this, "نسخ الرسالة: تم " + text.length() + " حرف");
            return;
        }
        SessLog.add(this, "نسخ الرسالة فشل: " + error);
        showTextDialog("النسخ التلقائي مش شغال على الجهاز", text, error);
    }

    /** بيرجع null لو النسخ نجح، أو نص الخطأ. */
    private String writeClipboard(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                return "clipboard_service_null";
            }
            cm.setPrimaryClip(ClipData.newPlainText("mudir", text));
            try {
                ClipData back = cm.getPrimaryClip();
                if (back != null && back.getItemCount() > 0) {
                    CharSequence got = back.getItemAt(0).coerceToText(this);
                    if (got != null && !text.equals(got.toString())) {
                        return "clipboard_mismatch " + got.toString().length() + "/" + text.length();
                    }
                }
            } catch (Throwable ignored) {
            }
            return null;
        } catch (Throwable e) {
            return e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    private void showTextDialog(String title, final String text, String detail) {
        TextView body = Ui.tv(this, text, 13, Ui.TXT, false);
        body.setTextIsSelectable(true);
        body.setPadding(Ui.dp(this, 12), Ui.dp(this, 8), Ui.dp(this, 12), Ui.dp(this, 8));
        ScrollView box = new ScrollView(this);
        box.addView(body);
        String msg = "الرسالة كاملة تحت، حددها بإيدك أو ابعتها بالمشاركة.";
        if (detail != null && !detail.isEmpty()) {
            msg = msg + "\n\n(" + detail + ")";
        }
        TextView note = Ui.tv(this, msg, 12, Ui.MUTED, false);
        note.setTextIsSelectable(true);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(1);
        wrap.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 4));
        wrap.addView(note);
        wrap.addView(box, new LinearLayout.LayoutParams(-1, Ui.dp(this, 220)));
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(wrap)
                .setPositiveButton("مشاركة", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        shareText(text);
                    }
                })
                .setNegativeButton("تمام", null)
                .show();
    }

    private void shareText(String text) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(send, "ابعت الرسالة"));
        } catch (Throwable e) {
            SessLog.add(this, "مشاركة فشلت: " + e);
            Toast.makeText(this, "تعذر فتح المشاركة", Toast.LENGTH_SHORT).show();
        }
    }

    private void openWhatsapp() {
        final String text = Pair.msg(this);
        try {
            Intent direct = new Intent(Intent.ACTION_SEND);
            direct.setType("text/plain");
            direct.putExtra(Intent.EXTRA_TEXT, text);
            direct.setPackage("com.whatsapp");
            startActivity(direct);
            return;
        } catch (Throwable e) {
            SessLog.add(this, "واتساب مباشر فشل: " + e);
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/?text=" + URLEncoder.encode(text, "UTF-8")));
            startActivity(intent);
            return;
        } catch (Throwable e) {
            SessLog.add(this, "واتساب لينك فشل: " + e);
        }
        Toast.makeText(this, "مفيش واتساب، اختار تطبيق من المشاركة", Toast.LENGTH_SHORT).show();
        shareText(text);
    }

    private void pasteKey() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                Toast.makeText(this, "الكليبورد فاضي", Toast.LENGTH_SHORT).show();
                return;
            }
            CharSequence text = clip.getItemAt(0).coerceToText(this);
            this.keyInput.setText(text == null ? "" : text.toString());
        } catch (Exception e) {
            Toast.makeText(this, "تعذر القراءة من الكليبورد", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkAndApprove() {
        final String raw = this.keyInput.getText() == null ? "" : this.keyInput.getText().toString().trim();
        if (raw.isEmpty()) {
            if (Pair.pairToken(this).length() < 64) {
                Toast.makeText(this, "اضغط «كود جديد» الأول عشان يتولّد رمز الربط", Toast.LENGTH_LONG).show();
                return;
            }
            confirmByCode();
            return;
        }
        this.approve.setEnabled(false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String fingerprint = null;
                String error = null;
                try {
                    fingerprint = Pair.checkKey(Pair.normalize(raw));
                } catch (Exception e) {
                    error = e.getMessage();
                }
                final String fp = fingerprint;
                final String message = error;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (message != null) {
                            approve.setEnabled(true);
                            Toast.makeText(PairActivity.this, "مفتاح غير صالح: " + message, Toast.LENGTH_LONG).show();
                            return;
                        }
                        confirm(fp, raw);
                    }
                });
            }
        }).start();
    }

    private void confirmByCode() {
        try {
            new AlertDialog.Builder(this)
                    .setTitle("ربط من غير مفتاح")
                    .setMessage("هيتربط الجهاز بالرمز اللي في الرسالة. صاحب الرمز هو اللي يقدر يبعت أوامر، والنتايج بتترجع له مشفّرة. مفيش حد تاني يقدر يتحكم في الجهاز.")
                    .setPositiveButton("موافقة", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            doAccept("");
                        }
                    })
                    .setNegativeButton("إلغاء", null)
                    .setCancelable(false)
                    .show();
        } catch (Throwable e) {
            SessLog.add(this, "نافذة الربط بالكود فشلت: " + e);
            Safe.toast(this, "تعذر فتح نافذة التأكيد");
        }
    }

    private void confirm(final String fingerprint, final String raw) {
        try {
        new AlertDialog.Builder(this)
                .setTitle("تأكيد الربط")
                .setMessage("بصمة المفتاح: " + fingerprint
                        + "\n\nقارنها بالبصمة اللي إنست قالها. لو مختلفة، ارفض. لو مطابقة، وافق وده معناه إن الجهاز هيستقبل أوامر من صاحب المفتاح ده بس.")
                .setPositiveButton("موافقة", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        doAccept(raw);
                    }
                })
                .setNegativeButton("رفض", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        approve.setEnabled(true);
                        Toast.makeText(PairActivity.this, "مفيش حاجة اتغيرت", Toast.LENGTH_SHORT).show();
                    }
                })
                .setCancelable(false)
                .show();
        } catch (Throwable e) {
            approve.setEnabled(true);
            SessLog.add(this, "نافذة تأكيد الربط فشلت: " + e);
            Safe.toast(this, "تعذر فتح نافذة التأكيد");
        }
    }

    private void doAccept(final String raw) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String error = null;
                try {
                    Pair.acceptKey(PairActivity.this, raw);
                    Tasks.setEnabled(PairActivity.this, true);
                    WatcherService.start(PairActivity.this);
                } catch (Exception e) {
                    error = e.getMessage();
                }
                final String message = error;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        approve.setEnabled(true);
                        if (message == null) {
                            Toast.makeText(PairActivity.this, "تم الربط", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(PairActivity.this, "تعذر الربط: " + message, Toast.LENGTH_LONG).show();
                        }
                        render();
                    }
                });
            }
        }).start();
    }
}
