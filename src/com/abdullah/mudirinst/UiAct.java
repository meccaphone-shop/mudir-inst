package com.abdullah.mudirinst;

import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class UiAct {
    static final int MAX_STEPS = 8;

    UiAct() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Removed duplicated region for block: B:25:0x00fc  */
    /* JADX WARN: Removed duplicated region for block: B:28:0x0106  */
    /* JADX WARN: Removed duplicated region for block: B:31:0x0111 A[LOOP:0: B:7:0x0024->B:31:0x0111, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:32:0x0115 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:37:0x012e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:42:0x00fe  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static JSONObject run(JSONObject jSONObject) throws Exception {
        if (!UiSess.active()) {
            throw new IllegalStateException("no_active_session");
        }
        if (!UiService.enabled()) {
            throw new IllegalStateException("accessibility_not_enabled");
        }
        JSONArray optJSONArray = jSONObject.optJSONArray("steps");
        if (optJSONArray == null || optJSONArray.length() == 0) {
            throw new IllegalArgumentException("params.steps required");
        }
        if (optJSONArray.length() > MAX_STEPS) {
            throw new IllegalArgumentException("max 8 steps");
        }
        JSONArray jSONArray = new JSONArray();
        String str = null;
        int i = 0;
        for (int i2 = 0; i2 < optJSONArray.length(); i2++) {
            JSONObject jSONObject2 = optJSONArray.getJSONObject(i2);
            try {
                jSONArray.put(step(jSONObject2));
            } catch (Exception e) {
                str = e.getMessage() == null ? String.valueOf(e) : e.getMessage();
                i = i2 + 1;
                break;
            }
        }
        JSONObject jSONObject3 = new JSONObject();
        jSONObject3.put("ok", str == null);
        jSONObject3.put("package", UiSess.pkg);
        jSONObject3.put("steps_done", jSONArray.length());
        jSONObject3.put("results", jSONArray);
        if (str != null) {
            jSONObject3.put("failed_at", i);
            jSONObject3.put("error", str);
        }
        return jSONObject3;
    }

    /* ينفّذ خطوة واحدة جوه جلسة مفتوحة. أي فشل بيرفع استثناء بيوقف باقي الخطوات. */
    static JSONObject step(JSONObject jSONObject) throws Exception {
        String optString = jSONObject.optString("do", "");
        if ("wait".equals(optString)) {
            int optInt = jSONObject.optInt("seconds", 0);
            if (optInt < 1 || optInt > 10) {
                throw new IllegalArgumentException("wait seconds 1..10");
            }
            Thread.sleep(optInt * 1000);
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("waited", optInt);
            return jSONObject2;
        }
        if ("assert_text".equals(optString)) {
            String string = jSONObject.getString("text");
            String lowerCase = string.toLowerCase();
            for (int i = 0; i < 4; i++) {
                if (UiService.exec("ui_read", new JSONObject()).optString("text", "").toLowerCase().contains(lowerCase)) {
                    JSONObject jSONObject3 = new JSONObject();
                    jSONObject3.put("asserted", true);
                    return jSONObject3;
                }
                Thread.sleep(2000L);
            }
            throw new IllegalStateException("الشاشة لا تحتوي «" + string + "»");
        }
        if ("read".equals(optString)) {
            return compact(UiService.exec("ui_read", jSONObject));
        }
        if ("tap".equals(optString) || "type".equals(optString) || "scroll".equals(optString) || "back".equals(optString) || "screenshot".equals(optString)) {
            return UiService.exec("ui_" + optString, jSONObject);
        }
        throw new IllegalArgumentException("unknown do: " + optString);
    }

    static JSONObject compact(JSONObject jSONObject) throws Exception {
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("package", jSONObject.optString("package"));
        String optString = jSONObject.optString("text", "");
        if (optString.length() > 500) {
            optString = optString.substring(0, 500);
        }
        jSONObject2.put("text", optString);
        JSONArray optJSONArray = jSONObject.optJSONArray("elements");
        JSONArray jSONArray = new JSONArray();
        if (optJSONArray != null) {
            for (int i = 0; i < optJSONArray.length() && jSONArray.length() < 40; i++) {
                JSONObject jSONObject3 = optJSONArray.getJSONObject(i);
                String optString2 = jSONObject3.optString("text", "");
                String optString3 = jSONObject3.optString("desc", "");
                String optString4 = jSONObject3.optString("id", "");
                if ((!optString2.isEmpty() || !optString3.isEmpty() || !optString4.isEmpty()) && (jSONObject3.optBoolean("clickable") || jSONObject3.has("editable") || !optString2.isEmpty() || !optString3.isEmpty())) {
                    JSONObject jSONObject4 = new JSONObject();
                    jSONObject4.put("ref", jSONObject3.optString("ref"));
                    if (!optString2.isEmpty()) {
                        if (optString2.length() > 40) {
                            optString2 = optString2.substring(0, 40);
                        }
                        jSONObject4.put("t", optString2);
                    }
                    if (!optString3.isEmpty()) {
                        if (optString3.length() > 40) {
                            optString3 = optString3.substring(0, 40);
                        }
                        jSONObject4.put("d", optString3);
                    }
                    if (!optString4.isEmpty()) {
                        jSONObject4.put("id", optString4);
                    }
                    jSONArray.put(jSONObject4);
                }
            }
        }
        jSONObject2.put("elements", jSONArray);
        return jSONObject2;
    }
}
