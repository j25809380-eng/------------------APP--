package com.example.sportsvenuebooking.view.service;

import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.view.BaseActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CheckInActivity extends BaseActivity<Object> {

    private TextView tvStatus;
    private TextView tvStreak;
    private Button btnCheckin;
    private LinearLayout llHistory;
    private LinearLayout llQuickActions;

    private int streak = 0;
    private boolean checkedInToday = false;
    private final List<String> history = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("MM月dd日", Locale.getDefault());

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_checkin; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        tvStatus = findViewById(R.id.tv_checkin_status);
        tvStreak = findViewById(R.id.tv_checkin_streak);
        btnCheckin = findViewById(R.id.btn_checkin);
        llHistory = findViewById(R.id.ll_checkin_history);
        llQuickActions = findViewById(R.id.ll_quick_actions);

        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
        if (btnCheckin != null) btnCheckin.setOnClickListener(v -> doCheckin());
    }

    @Override
    protected void initData() {
        // Load persisted check-in data
        SessionManager sm = AppApplication.getInstance().getSessionManager();
        if (sm != null) {
            streak = sm.getCheckinStreak();
            String lastDate = sm.getLastCheckinDate();
            String today = sdf.format(new Date());
            checkedInToday = today.equals(lastDate);
        }
        updateUI();
        renderQuickActions();
    }

    private void doCheckin() {
        if (checkedInToday) {
            Toast.makeText(this, "今日已打卡，明天继续加油！", Toast.LENGTH_SHORT).show();
            return;
        }
        checkedInToday = true;
        streak++;
        String today = sdf.format(new Date());
        history.add(0, today + " · 打卡成功 ✓");

        // Persist
        SessionManager sm = AppApplication.getInstance().getSessionManager();
        if (sm != null) {
            sm.saveCheckinStreak(streak);
            sm.saveLastCheckinDate(today);
        }

        Toast.makeText(this, "打卡成功！连续 " + streak + " 天", Toast.LENGTH_SHORT).show();
        updateUI();
    }

    private void updateUI() {
        if (checkedInToday) {
            tvStatus.setText("今日已打卡 ✓");
            tvStreak.setText("连续打卡 " + streak + " 天");
            btnCheckin.setText("今日已完成");
            btnCheckin.setEnabled(false);
            btnCheckin.setAlpha(0.5f);
        } else {
            tvStatus.setText("今日尚未打卡");
            tvStreak.setText("连续打卡 " + streak + " 天 · 继续坚持！");
            btnCheckin.setText("立即打卡");
            btnCheckin.setEnabled(true);
            btnCheckin.setAlpha(1f);
        }
        renderHistory();
    }

    private void renderHistory() {
        llHistory.removeAllViews();
        if (history.isEmpty()) {
            TextView empty = makeText("暂无打卡记录，开始你的第一次打卡吧！", 13, "#86868B");
            empty.setPadding(0, dp(8), 0, 0);
            llHistory.addView(empty);
            return;
        }
        for (String h : history) {
            TextView tv = makeText(h, 14, "#1D1D1F");
            tv.setBackgroundColor(Color.WHITE);
            tv.setPadding(dp(14), dp(12), dp(14), dp(12));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            p.setMargins(0, 0, 0, dp(4));
            tv.setLayoutParams(p);
            llHistory.addView(tv);
        }
    }

    private void renderQuickActions() {
        llQuickActions.removeAllViews();
        addAction("查看运动排行", "查看连续打卡和周排行情况",
                () -> Toast.makeText(this, "排行榜功能开发中", Toast.LENGTH_SHORT).show());
        addAction("兑换积分奖励", "连续打卡积分可兑换优惠券和场馆权益",
                () -> Toast.makeText(this, "积分兑换功能开发中", Toast.LENGTH_SHORT).show());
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
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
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
