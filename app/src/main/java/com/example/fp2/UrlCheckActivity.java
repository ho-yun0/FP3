package com.example.fp2;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fp2.security.RiskResult;
import com.example.fp2.security.UrlScanClient;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;

public class UrlCheckActivity extends AppCompatActivity {

    private EditText urlInput;
    private Button startCheckButton;
    private TextView resultText;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_url_check);

        View root = findViewById(R.id.main);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        ImageView backArrow = findViewById(R.id.backArrow);
        if (backArrow != null) {
            backArrow.setOnClickListener(v -> {
                Intent intent = new Intent(UrlCheckActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            });
        }

        urlInput = findViewById(R.id.urlInput);
        startCheckButton = findViewById(R.id.startCheckButton);
        resultText = findViewById(R.id.resultText);

        startCheckButton.setOnClickListener(v -> startCheck());
    }

    private void startCheck() {
        String raw = urlInput.getText().toString().trim();
        if (TextUtils.isEmpty(raw)) {
            toast("請先貼上網址或文字");
            return;
        }
        List<String> urls = extractUrls(raw);
        if (urls.isEmpty()) {
            toast("未偵測到有效網址，請確認格式");
            return;
        }

        startCheckButton.setEnabled(false);
        startCheckButton.setText("檢查中…");
        resultText.setText("找到 " + urls.size() + " 個連結，開始檢查（連線測試 + urlscan）…\n");

        // 請將引號內的文字換成你真正的 urlscan.io API Key
        String apiKey = "你的_API_KEY_填在這裡";
        UrlScanClient client = new UrlScanClient(apiKey);

        AtomicInteger done = new AtomicInteger(0);

        for (String u : urls) {
            // 開啟一個背景執行緒來處理 "檢查存在" + "API呼叫"
            new Thread(() -> {
                String targetUrl = normalizeUrl(u); // 先標準化網址 (補上 https://)

                // 步驟 1: 先檢查網址是否存在
                boolean exists = checkUrlExists(targetUrl);

                if (!exists) {
                    // 情況 A: 網址不存在
                    ArrayList<String> reasons = new ArrayList<>();
                    reasons.add("無法連線至此網站，可能網域名稱錯誤或伺服器已關閉。");

                    // 建立一個假的 RiskResult 來顯示錯誤
                    RiskResult result = new RiskResult(u, "該網址不存在", 0, reasons);

                    // 手動呼叫結果處理，並增加完成計數
                    onOneResult(urls.size(), done.incrementAndGet(), result);
                } else {
                    // 情況 B: 網址存在，繼續跑 urlscan
                    client.evaluate(targetUrl, new UrlScanClient.Callback() {
                        @Override
                        public void onSuccess(RiskResult rr) {
                            onOneResult(urls.size(), done.incrementAndGet(), rr);
                        }

                        @Override
                        public void onFailure(String message) {
                            ArrayList<String> rs = new ArrayList<>();
                            rs.add("查詢失敗：" + message);
                            RiskResult rr = new RiskResult(u, "未知", 0, rs);
                            onOneResult(urls.size(), done.incrementAndGet(), rr);
                        }
                    });
                }
            }).start();
        }
    }

    /**
     * 利用 HttpURLConnection 發送 HEAD 請求來測試網址是否存活
     */
    private boolean checkUrlExists(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            // 設定超時時間，避免等太久 (例如 5秒)
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            // 使用 HEAD 方法，只請求標頭不下載內容，速度較快
            connection.setRequestMethod("HEAD");

            // 處理某些網站不支援 HEAD 的情況，若失敗可考慮改用 GET (這裡簡化處理)
            int responseCode = connection.getResponseCode();

            // 只要回應碼不是 404 或 無法連線，通常視為存在 (200-399 正常, 401/403 也是存在只是沒權限)
            // 這裡簡單判斷：只要能拿到 responseCode 就算網站活著 (排除 Exception)
            return responseCode > 0;

        } catch (IOException e) {
            // 發生 IO 異常通常代表連線失敗 (DNS 解析失敗、Timeout、拒絕連線)
            return false;
        }
    }

    private void onOneResult(int total, int finished, RiskResult add) {
        runOnUiThread(() -> {
            StringBuilder sb = new StringBuilder(resultText.getText());
            sb.append("\n• ").append(add.url).append("\n")
                    .append("  結果：").append(add.verdict).append("\n"); // 稍微修改顯示文字，通用於不存在的情況

            // 如果有分數才顯示分數 (不存在的情況分數為0，可選擇不顯示或顯示0)
            if (!add.verdict.equals("該網址不存在")) {
                sb.append("  風險分數：").append(add.score).append("/100\n");
            }

            if (!add.summary.isEmpty()) sb.append("  摘要：").append(add.summary).append("\n");
            if (!add.advice.isEmpty())  sb.append("  建議：").append(add.advice).append("\n");
            for (String r : add.reasons) {
                if (r.startsWith("Categories:") || r.startsWith("Tags:")) continue;
                sb.append("    - ").append(r).append("\n");
            }
            resultText.setText(sb.toString());

            if (finished == total) {
                startCheckButton.setEnabled(true);
                startCheckButton.setText("開始檢查");
                toast("檢查完成");
            }
        });
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private List<String> extractUrls(String text) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        Matcher m = Patterns.WEB_URL.matcher(text);
        while (m.find()) {
            String found = m.group();
            found = found.replaceAll("[\\u3002\\uFF0C,.;:]+$", "");
            set.add(found);
        }
        if (set.isEmpty() && looksLikeDomain(text)) set.add(text);
        return new ArrayList<>(set);
    }

    private String normalizeUrl(String in) {
        String s = in.trim();
        if (s.matches("(?i)^https?://.+")) return s;
        return "https://" + s; // 預設補上 https
    }

    private boolean looksLikeDomain(String s) {
        return s.matches("(?i)^[a-z0-9.-]+\\.[a-z]{2,}(?:/.*)?$");
    }
}