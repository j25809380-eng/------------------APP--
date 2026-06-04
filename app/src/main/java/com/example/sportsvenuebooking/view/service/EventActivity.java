package com.example.sportsvenuebooking.view.service;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.example.sportsvenuebooking.view.venue.VenueDetailActivity;
import com.example.sportsvenuebooking.view.venue.VenueListActivity;

import java.util.List;

public class EventActivity extends BaseActivity<Object> {

    private LinearLayout llEventList;
    private LinearLayout llQuickActions;

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_event; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        llEventList = findViewById(R.id.ll_event_list);
        llQuickActions = findViewById(R.id.ll_quick_actions);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void initData() {
        renderEvents();
        renderQuickActions();
    }

    private void renderEvents() {
        llEventList.removeAllViews();
        addEventCard("天河周末三人篮球挑战赛", "5月31日 19:00-21:00", "天河篮球中心·1号馆",
                "报名中", "企业赛·三人制·8队上限",
                "适合公司组队或老朋友组队参赛，赛前30分钟统一签到，现场可领取号码布。",
                () -> openBestVenueForSport("BASKETBALL"));
        addEventCard("海珠社区羽毛球公开赛", "6月1日 08:30-12:00", "海珠体育公园·羽毛球馆",
                "即将开赛", "社区赛·双打·男女混合组",
                "覆盖晨间场和上午场，支持个人报名后自动匹配队友，适合附近居民参与。",
                () -> openBestVenueForSport("BADMINTON"));
        addEventCard("亲子运动嘉年华", "6月2日 09:00-11:30", "珠江新城综合健身房·多功能区",
                "名额紧张", "亲子组·趣味闯关·体验赛",
                "围绕跑跳投和协作闯关设计，家长和孩子一起完成关卡后可领取纪念奖牌。",
                this::openVenueList);
    }

    private void renderQuickActions() {
        llQuickActions.removeAllViews();
        addAction("查看热门赛事", "按项目、区域和组织方式筛选本周赛事", () -> openBestVenueForSport("BASKETBALL"));
        addAction("企业报名通道", "一键进入场馆预约流程，完成赛事席位预留", this::openVenueList);
    }

    private void addEventCard(String title, String time, String venue, String status, String tags, String desc, Runnable action) {
        LinearLayout card = makeCard();
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView tv = makeText(title, 17, "#1D1D1F");
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tv.setTypeface(Typeface.DEFAULT_BOLD);

        TextView sv = makeText(status, 11, "#FFFFFF");
        sv.setBackgroundResource(R.drawable.bg_venue_feature_pill);
        sv.setPadding(dp(10), dp(4), dp(10), dp(4));
        sv.setGravity(Gravity.CENTER);

        row.addView(tv); row.addView(sv); card.addView(row);

        TextView timeV = makeText("时间：" + time, 13, "#86868B");
        timeV.setPadding(0, dp(8), 0, 0); card.addView(timeV);

        TextView venueV = makeText("场地：" + venue, 13, "#86868B");
        venueV.setPadding(0, dp(4), 0, 0); card.addView(venueV);

        TextView tagsV = makeText(tags, 12, "#6C63FF");
        tagsV.setBackgroundResource(R.drawable.bg_glass_chip);
        tagsV.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tp.setMargins(0, dp(10), 0, 0); tagsV.setLayoutParams(tp); card.addView(tagsV);

        TextView descV = makeText(desc, 13, "#86868B");
        descV.setPadding(0, dp(10), 0, 0); card.addView(descV);

        TextView actV = makeText("查看详情  →", 13, "#6C63FF");
        actV.setTypeface(Typeface.DEFAULT_BOLD);
        actV.setPadding(0, dp(12), 0, 0); card.addView(actV);
        card.setOnClickListener(v -> action.run());
        llEventList.addView(card);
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

    private void openBestVenueForSport(String typeName) {
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        if (venues != null) {
            for (Venue v : venues) {
                if (v != null && v.getType() != null && typeName.equals(v.getType().name())) {
                    Intent i = new Intent(this, VenueDetailActivity.class);
                    i.putExtra("venueId", v.getId());
                    startActivity(i);
                    return;
                }
            }
        }
        openVenueList();
    }

    private void openVenueList() { startActivity(new Intent(this, VenueListActivity.class)); }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
