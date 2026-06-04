package com.example.sportsvenuebooking.view.service;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.view.BaseActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

public class CouponActivity extends BaseActivity<Object> {

    private LinearLayout llCouponList;
    private LinearLayout llRules;
    private SessionManager sessionManager;
    private final List<String> claimedCoupons = new ArrayList<>();

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_coupon; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        llCouponList = findViewById(R.id.ll_coupon_list);
        llRules = findViewById(R.id.ll_rules);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void initData() {
        sessionManager = AppApplication.getInstance().getSessionManager();
        loadClaimed();
        renderCoupons();
        renderRules();
    }

    private void loadClaimed() {
        claimedCoupons.clear();
        if (sessionManager == null) return;
        try {
            JSONArray arr = new JSONArray(sessionManager.getClaimedCouponsJson());
            for (int i = 0; i < arr.length(); i++) {
                String v = arr.optString(i, null);
                if (v != null && !v.trim().isEmpty()) claimedCoupons.add(v);
            }
        } catch (Exception ignored) {}
    }

    private void saveClaimed() {
        if (sessionManager == null) return;
        JSONArray arr = new JSONArray();
        for (String c : claimedCoupons) arr.put(c);
        sessionManager.saveClaimedCouponsJson(arr.toString());
    }

    private void renderCoupons() {
        llCouponList.removeAllViews();
        addCoupon("免费券·运动体验", "首次预约免费体验一次", "#FF6B6B", "free");
        addCoupon("满减券·20元抵扣", "预约满100元可抵扣20元", "#6C63FF", "discount");
        addCoupon("低峰券·工作日下午", "周一至周五 14:00-17:00 可用", "#38BDF8", "offpeak");
    }

    private void addCoupon(String title, String desc, String color, String id) {
        LinearLayout card = makeCard();
        card.setBackgroundColor(Color.WHITE);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        View dot = new View(this);
        dot.setLayoutParams(new LinearLayout.LayoutParams(dp(6), LinearLayout.LayoutParams.MATCH_PARENT));
        dot.setBackgroundColor(Color.parseColor(color));
        row.addView(dot);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), 0, 0, 0);
        content.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tv = makeText(title, 17, "#1D1D1F");
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(tv);

        TextView dv = makeText(desc, 13, "#86868B");
        dv.setPadding(0, dp(4), 0, 0);
        content.addView(dv);

        row.addView(content);

        boolean claimed = claimedCoupons.contains(title);
        TextView btn = makeText(claimed ? "已领取" : "立即领取", 13, claimed ? "#86868B" : "#FFFFFF");
        btn.setBackgroundResource(claimed ? 0 : R.drawable.bg_venue_feature_pill);
        btn.setPadding(dp(14), dp(8), dp(14), dp(8));
        if (claimed) btn.setBackgroundColor(Color.parseColor("#F0F0F3"));
        btn.setGravity(android.view.Gravity.CENTER);
        btn.setOnClickListener(v -> {
            if (claimedCoupons.contains(title)) {
                Toast.makeText(this, "已领取过该券", Toast.LENGTH_SHORT).show();
                return;
            }
            claimedCoupons.add(title);
            saveClaimed();
            Toast.makeText(this, "领取成功！", Toast.LENGTH_SHORT).show();
            renderCoupons();
        });
        row.addView(btn);
        card.addView(row);
        llCouponList.addView(card);
    }

    private void renderRules() {
        llRules.removeAllViews();
        addRule("1. 每张券仅限本地示意领取和保存，后续可扩展为真实核销");
        addRule("2. 免费券适用于首次预约任意场馆的体验场次");
        addRule("3. 满减券需在预约时选择使用，单笔订单限用一张");
        addRule("4. 低峰券仅限工作日 14:00-17:00 时段使用");
        addRule("5. 可在个人中心继续查看领取状态");
    }

    private void addRule(String text) {
        TextView tv = makeText(text, 13, "#86868B");
        tv.setPadding(0, dp(6), 0, 0);
        llRules.addView(tv);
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

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
