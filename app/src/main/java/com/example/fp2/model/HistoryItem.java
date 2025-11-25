package com.example.fp2.model;

public class HistoryItem {
    // 定義類型常數，方便辨識
    public static final int TYPE_URL = 0;
    public static final int TYPE_AUDIO = 1;
    public static final int TYPE_IMAGE = 2;

    private int type;          // 類型 (0=網址, 1=錄音, 2=圖片)
    private String title;      // 標題 (例如：網址檢查結果)
    private String riskLevel;  // 風險 (高/中/低)
    private String date;       // 日期
    private String content;    // 內容 (網址字串、或是錄音/圖片的檔名或路徑)
    private String resultDetail; // 詳細的檢查結果文字 (逐字稿、辨識內容)

    public HistoryItem(int type, String title, String riskLevel, String date, String content, String resultDetail) {
        this.type = type;
        this.title = title;
        this.riskLevel = riskLevel;
        this.date = date;
        this.content = content;
        this.resultDetail = resultDetail;
    }

    public int getType() { return type; }
    public String getTitle() { return title; }
    public String getRiskLevel() { return riskLevel; }
    public String getDate() { return date; }
    public String getContent() { return content; }
    public String getResultDetail() { return resultDetail; }
}