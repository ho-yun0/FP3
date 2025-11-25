package com.example.fp2;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fp2.model.HistoryItem;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<HistoryItem> dataList;
    private Context context; // 新增 Context 用於跳轉

    // 定義顏色常數
    private final int COLOR_HIGH = Color.parseColor("#E74C3C"); // 紅
    private final int COLOR_MID = Color.parseColor("#E67E22");  // 橘
    private final int COLOR_LOW = Color.parseColor("#27AE60");  // 綠

    // 建構子加入 Context
    public HistoryAdapter(Context context, List<HistoryItem> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryItem item = dataList.get(position);

        // 設定標題與日期
        holder.tvResultTitle.setText(item.getTitle());
        holder.tvDate.setText(item.getDate());

        // --- 核心邏輯：判斷風險等級並變色 ---
        String risk = item.getRiskLevel();
        holder.tvRiskLevel.setText("風險程度-" + risk);

        if ("高".equals(risk)) {
            holder.tvRiskLevel.setTextColor(COLOR_HIGH);
        } else if ("中".equals(risk)) {
            holder.tvRiskLevel.setTextColor(COLOR_MID);
        } else if ("低".equals(risk)) {
            holder.tvRiskLevel.setTextColor(COLOR_LOW);
        } else {
            holder.tvRiskLevel.setTextColor(Color.GRAY);
        }

        // --- 點擊事件：點擊整個格子跳轉 ---
        // 在 onBindViewHolder 裡面的 setOnClickListener 修改如下：

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HistoryDetailActivity.class); // 改為新的 Activity 名稱

            // 傳遞所有需要的資料
            intent.putExtra("TYPE", item.getType());
            intent.putExtra("TITLE", item.getTitle());
            intent.putExtra("RISK_LEVEL", item.getRiskLevel());
            intent.putExtra("CONTENT", item.getContent());   // 新增：網址或檔名
            intent.putExtra("DETAIL", item.getResultDetail()); // 新增：詳細結果文字

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvResultTitle, tvRiskLevel, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvResultTitle = itemView.findViewById(R.id.tv_result_title);
            tvRiskLevel = itemView.findViewById(R.id.tv_risk_level);
            tvDate = itemView.findViewById(R.id.tv_date);
        }
    }
}