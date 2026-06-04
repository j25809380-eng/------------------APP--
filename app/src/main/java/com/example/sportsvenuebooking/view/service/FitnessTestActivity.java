package com.example.sportsvenuebooking.view.service;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.example.sportsvenuebooking.view.venue.VenueDetailActivity;
import com.example.sportsvenuebooking.view.venue.VenueListActivity;

import java.util.List;

public class FitnessTestActivity extends BaseActivity<Object> {

    private LinearLayout llTestItems;
    private LinearLayout llQuickActions;

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_fitness_test; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        llTestItems = findViewById(R.id.ll_test_items);
        llQuickActions = findViewById(R.id.ll_quick_actions);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void initData() {
        renderTestItems();
        renderQuickActions();
    }

    private void renderTestItems() {
        llTestItems.removeAllViews();
        addTestItem("身体成分分析", "测量体脂率、肌肉量、水分等基础指标", "约15分钟");
        addTestItem("心肺功能测试", "台阶测试或功率车测试，评估心血管耐力", "约10分钟");
        addTestItem("柔韧性评估", "坐位体前屈测试，评估身体柔韧度", "约5分钟");
        addTestItem("力量测试", "握力、俯卧撑、仰卧起坐等基础力量评估", "约10分钟");
        addTestItem("平衡能力测试", "单脚站立、闭眼站立等平衡能力评估", "约5分钟");
    }

    private void addTestItem(String title, String desc, String duration) {
        LinearLayout card = makeCard();
        card.setBackgroundColor(Color.WHITE);

        TextView tv = makeText(title, 17, "#1D1D1F");
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);

        TextView dv = makeText(desc, 13, "#86868B");
        dv.setPadding(0, dp(4), 0, 0);
        card.addView(dv);

        TextView dur = makeText("⏱ " + duration, 12, "#6C63FF");
        dur.setPadding(0, dp(6), 0, 0);
        card.addView(dur);

        llTestItems.addView(card);
    }

    private void renderQuickActions() {
        llQuickActions.removeAllViews();
        addAction("预约体测", "选择最近时段，进入体测预约流程", this::openBestTestVenue);
        addAction("查看体测报告", "展示评估结果、建议和历史记录", this::openBestTestVenue);
    }

    private void addAction(String title, String desc, Runnable action) {
        LinearLayout card = makeCard();
        card.setBackgroundColor(Color.parseColor("#F5F8FF"));
        TextView tv = makeText(title, 16, "#1D1D1F");
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);
        TextView dv = makeText(desc, 13, "#86868B");
        dv.setPadding(0, dp(6), 0, 0);
        card.addView(dv);
        card.setOnClickListener(v -> action.run());
        llQuickActions.addView(card);
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(p);
        return card;
    }

    private TextView makeText(String text, int sp, String color) {
        TextView tv = new TextView(this);
        tv.setText(text); tv.setTextSize(sp); tv.setTextColor(Color.parseColor(color));
        return tv;
    }

    private void openBestTestVenue() {
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        if (venues != null) {
            for (Venue v : venues) {
                if (v != null && v.getFacilities() != null) {
                    for (String f : v.getFacilities()) {
                        if (f != null && f.contains("体测")) {
                            Intent i = new Intent(this, VenueDetailActivity.class);
                            i.putExtra("venueId", v.getId());
                            startActivity(i);
                            return;
                        }
                    }
                }
            }
            // Fallback: 珠江新城综合健身房
            for (Venue v : venues) {
                if (v != null && "珠江新城综合健身房".equals(v.getName())) {
                    Intent i = new Intent(this, VenueDetailActivity.class);
                    i.putExtra("venueId", v.getId());
                    startActivity(i);
                    return;
                }
            }
        }
        startActivity(new Intent(this, VenueListActivity.class));
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
