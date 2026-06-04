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

public class TrainingActivity extends BaseActivity<Object> {

    private LinearLayout llCourseList;
    private LinearLayout llQuickActions;

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_training; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        llCourseList = findViewById(R.id.ll_course_list);
        llQuickActions = findViewById(R.id.ll_quick_actions);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void initData() {
        renderCourses();
        renderQuickActions();
    }

    private void renderCourses() {
        llCourseList.removeAllViews();
        addCourseCard("篮球教练课", "专业教练指导，提升投篮和战术配合", "90分钟", "¥200/节", "白云体育馆",
                () -> openVenueByKeyword("篮球"));
        addCourseCard("羽毛球公益课", "社区公益课程，低收费高质量", "60分钟", "¥30/节", "海珠体育公园",
                () -> openVenueByKeyword("羽毛球"));
        addCourseCard("瑜伽普拉提课程", "修身塑形，改善体态和柔韧性", "75分钟", "¥150/节", "白云瑜伽普拉提馆",
                () -> openVenueByKeyword("瑜伽"));
        addCourseCard("青少年游泳课", "6-16岁青少年专属，安全教学", "60分钟", "¥120/节", "广州大学城游泳馆",
                () -> openVenueByKeyword("游泳"));
    }

    private void renderQuickActions() {
        llQuickActions.removeAllViews();
        addAction("查看全部课程", "按教练课、公益课和青少年课程筛选", this::openVenueList);
        addAction("预约试听课", "选择合适的场馆和时段进行试听预约", this::openVenueList);
    }

    private void addCourseCard(String title, String desc, String duration, String price, String venue, Runnable action) {
        LinearLayout card = makeCard();
        card.setBackgroundColor(Color.WHITE);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tv = makeText(title, 17, "#1D1D1F");
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        left.addView(tv);

        TextView dv = makeText(desc, 13, "#86868B");
        dv.setPadding(0, dp(4), 0, 0);
        left.addView(dv);

        TextView meta = makeText(duration + " · " + venue, 12, "#86868B");
        meta.setPadding(0, dp(6), 0, 0);
        left.addView(meta);

        row.addView(left);

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(android.view.Gravity.END);

        TextView priceV = makeText(price, 20, "#FF6B6B");
        priceV.setTypeface(Typeface.DEFAULT_BOLD);
        right.addView(priceV);

        row.addView(right);
        card.addView(row);
        card.setOnClickListener(v -> action.run());
        llCourseList.addView(card);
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

    private void openVenueByKeyword(String keyword) {
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        if (venues != null) {
            for (Venue v : venues) {
                if (v != null && v.getName() != null && v.getName().contains(keyword)) {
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
