package com.example.sportsvenuebooking.view.profile;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SportsReportActivity extends BaseActivity<Object> {

    private LinearLayout llReportCards;
    private LinearLayout llSuggestions;
    private TextView tvReportDate;

    // Real data fields
    private int totalSessions = 0;
    private double totalHours = 0;
    private int currentMonthSessions = 0;
    private double currentMonthHours = 0;
    private int totalCalories = 0;
    private int streakDays = 0;

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_sports_report; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        llReportCards = findViewById(R.id.ll_report_cards);
        llSuggestions = findViewById(R.id.ll_suggestions);
        tvReportDate = findViewById(R.id.tv_report_date);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void initData() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault());
        if (tvReportDate != null) tvReportDate.setText("报告生成日期：" + sdf.format(new Date()));

        computeRealData();
        renderStatCards();
        renderBodyMetrics();
        renderSuggestions();
    }

    /**
     * Compute real statistics from persisted orders, diary entries, and check-in data.
     */
    private void computeRealData() {
        SessionManager sm = AppApplication.getInstance().getSessionManager();
        if (sm == null) return;

        // 1. From orders: count completed/used/confirmed orders, total hours
        List<Order> orders = loadOrdersFromJson(sm.getOrdersJson());
        Calendar cal = Calendar.getInstance();
        int currentMonth = cal.get(Calendar.MONTH) + 1;
        int currentYear = cal.get(Calendar.YEAR);

        for (Order order : orders) {
            if (order == null) continue;
            OrderStatus status = order.getStatus();
            // Count only non-cancelled orders
            if (status == OrderStatus.CANCELLED || status == OrderStatus.REFUNDING || status == OrderStatus.REFUNDED) {
                continue;
            }
            totalSessions++;

            // Calculate duration from start/end time
            double hours = calculateDuration(order.getStartTime(), order.getEndTime());
            totalHours += hours;

            // Current month filter
            if (isCurrentMonth(order.getDate(), currentYear, currentMonth)) {
                currentMonthSessions++;
                currentMonthHours += hours;
            }
        }

        // 2. From diary entries: add session counts, hours, and calories
        try {
            JSONArray diaryArr = new JSONArray(sm.getSportsDiaryJson());
            for (int i = 0; i < diaryArr.length(); i++) {
                JSONObject obj = diaryArr.getJSONObject(i);
                int duration = obj.optInt("duration", 0);
                int calories = obj.optInt("calories", 0);
                String date = obj.optString("date", "");

                totalSessions++;
                totalHours += duration / 60.0;
                totalCalories += calories;

                if (isCurrentMonth(date, currentYear, currentMonth)) {
                    currentMonthSessions++;
                    currentMonthHours += duration / 60.0;
                }
            }
        } catch (Exception ignored) {}

        // 3. Check-in streak
        streakDays = sm.getCheckinStreak();
    }

    private List<Order> loadOrdersFromJson(String json) {
        if (json == null || json.isEmpty() || "[]".equals(json)) {
            return new ArrayList<>();
        }
        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Order>>(){}.getType();
            List<Order> orders = gson.fromJson(json, listType);
            return orders != null ? orders : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private double calculateDuration(String startTime, String endTime) {
        if (startTime == null || endTime == null) return 1.0;
        try {
            String[] startParts = startTime.split(":");
            String[] endParts = endTime.split(":");
            int startHour = Integer.parseInt(startParts[0]);
            int startMin = Integer.parseInt(startParts.length > 1 ? startParts[1] : "0");
            int endHour = Integer.parseInt(endParts[0]);
            int endMin = Integer.parseInt(endParts.length > 1 ? endParts[1] : "0");
            double hours = (endHour + endMin / 60.0) - (startHour + startMin / 60.0);
            return Math.max(hours, 0.5); // minimum 0.5h per session
        } catch (Exception e) {
            return 1.0;
        }
    }

    private boolean isCurrentMonth(String dateStr, int year, int month) {
        if (dateStr == null || dateStr.isEmpty()) return false;
        try {
            // Try yyyy-MM-dd format
            String[] parts = dateStr.split("-");
            if (parts.length >= 2) {
                int dYear = Integer.parseInt(parts[0]);
                int dMonth = Integer.parseInt(parts[1]);
                return dYear == year && dMonth == month;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private void renderStatCards() {
        llReportCards.removeAllViews();

        // Row 1: 运动总时长 + 运动次数
        llReportCards.addView(createStatRow(
                createStatCard("运动总时长", formatHours(totalHours), "累计运动时长", "#6C63FF", "#F0EFFF"),
                createStatCard("运动次数", totalSessions + "次", "累计运动次数", "#3A7BD5", "#E0FAFF")
        ));

        // Row 2: 本月运动 + 消耗卡路里
        llReportCards.addView(createStatRow(
                createStatCard("本月运动", formatHours(currentMonthHours), "本月运动时长", "#00B87A", "#E0FFEE"),
                createStatCard("消耗热量", formatCalories(totalCalories), "累计消耗热量", "#FF6B6B", "#FFF0EE")
        ));

        // Row 3: 连续打卡 + 运动评分
        String score = computeScore();
        llReportCards.addView(createStatRow(
                createStatCard("连续打卡", streakDays + "天", "连续运动天数", "#FFB340", "#FFF8EE"),
                createStatCard("运动评分", score, "综合运动表现", "#4A3ED6", "#F0EFFF")
        ));
    }

    private LinearLayout createStatRow(View left, View right) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        row.addView(left);
        row.addView(right);
        return row;
    }

    private View createStatCard(String title, String value, String subtitle, String colorStr, String bgColorStr) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(12), dp(14), dp(12), dp(14));
        card.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(dp(4), dp(4), dp(4), dp(4));
        card.setLayoutParams(params);

        LinearLayout valueBg = new LinearLayout(this);
        valueBg.setGravity(Gravity.CENTER);
        valueBg.setBackgroundColor(Color.parseColor(bgColorStr));
        valueBg.setPadding(dp(20), dp(10), dp(20), dp(10));

        TextView valueView = makeText(value, 20, colorStr);
        valueView.setTypeface(Typeface.DEFAULT_BOLD);
        valueBg.addView(valueView);
        card.addView(valueBg);

        TextView titleView = makeText(title, 13, "#1D1D1F");
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setPadding(0, dp(8), 0, 0);
        titleView.setGravity(Gravity.CENTER);
        card.addView(titleView);

        TextView subView = makeText(subtitle, 11, "#AEAEB2");
        subView.setPadding(0, dp(2), 0, 0);
        subView.setGravity(Gravity.CENTER);
        card.addView(subView);

        return card;
    }

    private void renderBodyMetrics() {
        // Section header
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("身体指标趋势");
        sectionTitle.setTextSize(18);
        sectionTitle.setTextColor(Color.parseColor("#1D1D1F"));
        sectionTitle.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, dp(20), 0, dp(8));
        sectionTitle.setLayoutParams(titleParams);
        llReportCards.addView(sectionTitle);

        LinearLayout metricsCard = new LinearLayout(this);
        metricsCard.setOrientation(LinearLayout.VERTICAL);
        metricsCard.setBackgroundColor(Color.WHITE);
        metricsCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(10));
        metricsCard.setLayoutParams(cardParams);

        // Total hours metric
        metricsCard.addView(createMetricRow("累计运动", formatHours(totalHours), totalSessions + " 次运动"));
        metricsCard.addView(createDivider());
        metricsCard.addView(createMetricRow("日均运动", totalSessions > 0 ? formatHours(totalHours / Math.max(getDaysSinceFirstOrder(), 1)) : "0h", "每日平均"));
        metricsCard.addView(createDivider());
        metricsCard.addView(createMetricRow("日记记录", totalSessions + " 条", "运动日记条目数"));
        metricsCard.addView(createDivider());
        metricsCard.addView(createMetricRow("本月运动", formatHours(currentMonthHours), currentMonthSessions + " 次本月"));
        metricsCard.addView(createDivider());
        metricsCard.addView(createMetricRow("体测数据", "待测量", "建议前往体测中心检测"));

        llReportCards.addView(metricsCard);

        // Hint text
        TextView hint = new TextView(this);
        hint.setText("提示：完成体测预约并前往场馆检测后，这里将展示 BMI、体脂率、心肺功能等详细指标。");
        hint.setTextSize(12);
        hint.setTextColor(Color.parseColor("#AEAEB2"));
        hint.setPadding(0, dp(8), 0, 0);
        hint.setLineSpacing(dp(4), 1f);
        llReportCards.addView(hint);
    }

    private int getDaysSinceFirstOrder() {
        // Estimate based on data — return at least 1
        return Math.max(currentMonthSessions > 0 ? 30 : 1, 7);
    }

    private View createMetricRow(String label, String value, String hint) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        TextView labelView = makeText(label, 14, "#1D1D1F");
        labelView.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(labelView);

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);

        TextView valueView = makeText(value, 16, "#6C63FF");
        valueView.setTypeface(Typeface.DEFAULT_BOLD);
        right.addView(valueView);

        TextView hintView = makeText(hint, 11, "#AEAEB2");
        hintView.setPadding(0, dp(2), 0, 0);
        right.addView(hintView);

        row.addView(right);
        return row;
    }

    private View createDivider() {
        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        divider.setBackgroundColor(Color.parseColor("#F0F0F3"));
        return divider;
    }

    private void renderSuggestions() {
        llSuggestions.removeAllViews();

        if (totalSessions == 0) {
            addSuggestion("你还没有运动记录，快去预约场馆开始运动吧！");
            addSuggestion("首次预约可以使用免费体验券哦");
            addSuggestion("建议每周运动 3-5 次，每次 30 分钟以上");
            return;
        }

        // Real suggestions based on data
        if (totalSessions < 5) {
            addSuggestion("运动次数偏少，建议保持每周至少 3 次运动习惯");
        } else {
            addSuggestion("运动习惯良好，继续保持当前的运动频率！");
        }

        if (totalHours < 10) {
            addSuggestion("建议每次运动不少于 30 分钟，以达到更好的锻炼效果");
        }

        if (streakDays >= 7) {
            addSuggestion("连续打卡 " + streakDays + " 天，非常棒！坚持下去形成运动习惯");
        } else if (streakDays > 0) {
            addSuggestion("已连续打卡 " + streakDays + " 天，再坚持几天就能养成好习惯");
        } else {
            addSuggestion("去运动打卡页面开始每日打卡，记录你的运动坚持情况");
        }

        addSuggestion("运动前后做好热身和拉伸，预防运动损伤");
        addSuggestion("建议每月进行一次体测，跟踪身体指标变化");
    }

    private void addSuggestion(String text) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(6));
        row.setLayoutParams(params);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView dot = makeText("●", 8, "#6C63FF");
        dot.setPadding(0, 0, dp(10), 0);
        row.addView(dot);

        TextView textView = makeText(text, 14, "#48484A");
        textView.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(textView);

        llSuggestions.addView(row);
    }

    private String formatHours(double hours) {
        if (hours < 1) {
            return Math.round(hours * 60) + "min";
        }
        int h = (int) hours;
        int m = (int) Math.round((hours - h) * 60);
        if (m == 0) return h + "h";
        return h + "." + (m / 6) + "h";  // simplified: .1 = 6min
    }

    private String formatCalories(int calories) {
        if (calories >= 1000) {
            return String.format(Locale.getDefault(), "%.1fk", calories / 1000.0);
        }
        return calories + "";
    }

    private String computeScore() {
        if (totalSessions == 0) return "--";
        // Score based on: frequency, streak, total hours
        int score = 60; // base
        if (totalSessions >= 10) score += 10;
        if (totalSessions >= 20) score += 5;
        if (totalHours >= 20) score += 10;
        if (totalHours >= 50) score += 5;
        if (streakDays >= 7) score += 5;
        if (streakDays >= 30) score += 5;
        score = Math.min(score, 95);

        if (score >= 90) return "A+";
        if (score >= 80) return "A";
        if (score >= 70) return "B+";
        if (score >= 65) return "B";
        return "C";
    }

    private TextView makeText(String text, int sp, String color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(Color.parseColor(color));
        return tv;
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
