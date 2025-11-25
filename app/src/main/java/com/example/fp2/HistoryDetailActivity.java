package com.example.fp2;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fp2.model.HistoryItem;

public class HistoryDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_detail);

        // 1. 初始化元件
        ImageView btnBack = findViewById(R.id.btn_back);
        TextView tvPageTitle = findViewById(R.id.tv_page_title); // 大標題
        TextView tvResultSubtitle = findViewById(R.id.tv_result_subtitle); // 下方結果區的副標題
        TextView tvResultDetail = findViewById(R.id.tv_result_detail); // 詳細內容

        btnBack.setOnClickListener(v -> finish());

        // 2. 接收資料
        int type = getIntent().getIntExtra("TYPE", 0);
        String content = getIntent().getStringExtra("CONTENT");
        String detail = getIntent().getStringExtra("DETAIL");

        // 設定詳細內容 (共用)
        tvResultDetail.setText(detail);

        // 3. 取得三個輸入區塊
        LinearLayout layoutInputUrl = findViewById(R.id.layout_input_url);
        LinearLayout layoutInputAudio = findViewById(R.id.layout_input_audio);
        LinearLayout layoutInputImage = findViewById(R.id.layout_input_image);

        // 先全部隱藏
        layoutInputUrl.setVisibility(View.GONE);
        layoutInputAudio.setVisibility(View.GONE);
        layoutInputImage.setVisibility(View.GONE);

        // 4. 根據類型設定：(1) 顯示哪個區塊 (2) 大標題文字 (3) 副標題文字
        if (type == HistoryItem.TYPE_URL) {
            // --- 網址 ---
            layoutInputUrl.setVisibility(View.VISIBLE);

            // 設定標題
            tvPageTitle.setText("網址檢查結果");
            tvResultSubtitle.setText("檢查結果");

            TextView tvUrlContent = findViewById(R.id.tv_url_content);
            tvUrlContent.setText(content);

        } else if (type == HistoryItem.TYPE_AUDIO) {
            // --- 錄音 ---
            layoutInputAudio.setVisibility(View.VISIBLE);

            // 設定標題
            tvPageTitle.setText("錄音判別結果");
            tvResultSubtitle.setText("判別結果");

            TextView tvAudioContent = findViewById(R.id.tv_audio_content);
            tvAudioContent.setText(content); // 或顯示 "(錄音檔)"

        } else if (type == HistoryItem.TYPE_IMAGE) {
            // --- 圖片 ---
            layoutInputImage.setVisibility(View.VISIBLE);

            // 設定標題
            tvPageTitle.setText("截圖辨識結果");
            tvResultSubtitle.setText("辨識結果");

            // 若要顯示圖片，可在此處載入
            // ImageView imgContent = findViewById(R.id.img_content);
        }
    }
}