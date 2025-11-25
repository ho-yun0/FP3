package com.example.fp2;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView; // 記得匯入 ImageView
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fp2.model.HistoryItem;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // --- 1. 設定返回鍵功能 ---
        // 假設 XML 裡的返回按鈕 ID 是 btn_back
        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish()); // 結束這個 Activity，回到上一頁
        }

        // --- 初始化 RecyclerView 與 空狀態畫面 ---
        RecyclerView recyclerView = findViewById(R.id.recycler_history);
        View emptyState = findViewById(R.id.layout_empty_state);

        // --- 2. 建立資料：高中低風險各一個 ---
        List<HistoryItem> fakeData = new ArrayList<>();

        // (1) 截圖結果 (高風險 - 紅色)
        // 模擬詐騙簡訊截圖
        fakeData.add(new HistoryItem(
                HistoryItem.TYPE_IMAGE,
                "截圖辨識結果",
                "高",
                "2025-11-26",
                "scam_sms_screenshot.jpg",
                "【OCR文字辨識】\n您的銀行帳戶因異常操作即將凍結，請立即點擊下方連結驗證身分...\n\n【分析結果】\n偵測到極高風險關鍵字「帳戶凍結」、「連結驗證」。此為常見釣魚詐騙手法，請絕對不要點擊連結。"
        ));

        // (2) 錄音結果 (中風險 - 橘色)
        // 模擬投資話術，雖然不確定是詐騙但有風險
        fakeData.add(new HistoryItem(
                HistoryItem.TYPE_AUDIO,
                "錄音判別結果",
                "中",
                "2025-11-25",
                "unknown_call_record.mp3",
                "【逐字稿摘要】\nA: 您好，這裡有檔飆股保證獲利，現在進場只要...\nB: 我再考慮一下。\n\n【分析結果】\n對話中包含「保證獲利」、「飆股」等投資推銷話術。雖然無法確認是否為詐騙，但建議提高警覺，切勿輕易匯款。"
        ));

        // (3) 網址結果 (低風險 - 綠色)
        // 模擬正常網站
        fakeData.add(new HistoryItem(
                HistoryItem.TYPE_URL,
                "網址檢查結果",
                "低",
                "2025-11-24",
                "https://www.google.com",
                "【系統檢測】\n此網址在多個資安資料庫中信譽良好。\nSSL 憑證：有效\n惡意軟體：未偵測\n\n安全等級：Safe (安全)"
        ));

        // --- 3. 顯示邏輯：有資料顯示列表，沒資料顯示空畫面 ---
        if (fakeData.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            // 設定 Adapter
            HistoryAdapter adapter = new HistoryAdapter(this, fakeData);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);
        }
    }
}