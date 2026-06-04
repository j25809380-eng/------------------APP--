package com.example.sportsvenuebooking.view.profile;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.view.BaseActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SportsDiaryActivity extends BaseActivity<Object> {

    private LinearLayout llDiaryList;
    private TextView tvEmptyHint;
    private SessionManager sessionManager;
    private final List<DiaryEntry> entries = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("MM月dd日 EEEE", Locale.getDefault());

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_sports_diary; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        Button btnAdd = findViewById(R.id.btn_add_diary);
        llDiaryList = findViewById(R.id.ll_diary_list);
        tvEmptyHint = findViewById(R.id.tv_empty_hint);

        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
        if (btnAdd != null) btnAdd.setOnClickListener(v -> showAddDiaryDialog());
    }

    @Override
    protected void initData() {
        sessionManager = AppApplication.getInstance().getSessionManager();
        loadEntries();
        renderDiaryList();
    }

    private void loadEntries() {
        entries.clear();
        if (sessionManager == null) return;
        try {
            JSONArray arr = new JSONArray(sessionManager.getSportsDiaryJson());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                DiaryEntry entry = new DiaryEntry();
                entry.date = obj.optString("date", "");
                entry.sportType = obj.optString("sportType", "");
                entry.duration = obj.optInt("duration", 0);
                entry.note = obj.optString("note", "");
                entry.calories = obj.optInt("calories", 0);
                entries.add(entry);
            }
        } catch (Exception ignored) {}
    }

    private void saveEntries() {
        if (sessionManager == null) return;
        JSONArray arr = new JSONArray();
        for (DiaryEntry e : entries) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("date", e.date);
                obj.put("sportType", e.sportType);
                obj.put("duration", e.duration);
                obj.put("note", e.note);
                obj.put("calories", e.calories);
                arr.put(obj);
            } catch (Exception ignored) {}
        }
        sessionManager.saveSportsDiaryJson(arr.toString());
    }

    private void renderDiaryList() {
        llDiaryList.removeAllViews();
        if (entries.isEmpty()) {
            tvEmptyHint.setVisibility(View.VISIBLE);
            llDiaryList.setVisibility(View.GONE);
            return;
        }
        tvEmptyHint.setVisibility(View.GONE);
        llDiaryList.setVisibility(View.VISIBLE);

        // Sort by date descending
        List<DiaryEntry> sorted = new ArrayList<>(entries);
        sorted.sort((a, b) -> b.date.compareTo(a.date));

        for (int i = 0; i < sorted.size(); i++) {
            llDiaryList.addView(createDiaryCard(sorted.get(i), i));
        }
    }

    private View createDiaryCard(DiaryEntry entry, int index) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(params);

        // Header row: date + delete
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        String dateDisplay;
        try {
            Date d = dateFormat.parse(entry.date);
            dateDisplay = displayFormat.format(d);
        } catch (Exception e) {
            dateDisplay = entry.date;
        }

        TextView dateView = makeText(dateDisplay, 15, "#6C63FF");
        dateView.setTypeface(Typeface.DEFAULT_BOLD);
        dateView.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(dateView);

        // Sport type tag
        TextView sportTag = makeText(entry.sportType, 11, "#FFFFFF");
        sportTag.setBackgroundResource(R.drawable.bg_venue_feature_pill);
        sportTag.setPadding(dp(10), dp(3), dp(10), dp(3));
        sportTag.setGravity(Gravity.CENTER);
        header.addView(sportTag);
        card.addView(header);

        // Detail row
        LinearLayout detail = new LinearLayout(this);
        detail.setOrientation(LinearLayout.HORIZONTAL);
        detail.setPadding(0, dp(8), 0, 0);

        TextView durationView = makeText("⏱ " + entry.duration + "分钟", 13, "#86868B");
        durationView.setPadding(0, 0, dp(16), 0);
        detail.addView(durationView);

        TextView calorieView = makeText("🔥 " + entry.calories + " kcal", 13, "#86868B");
        detail.addView(calorieView);
        card.addView(detail);

        // Note
        if (entry.note != null && !entry.note.trim().isEmpty()) {
            TextView noteView = makeText("📝 " + entry.note, 13, "#48484A");
            noteView.setPadding(0, dp(6), 0, 0);
            card.addView(noteView);
        }

        // Delete button
        TextView btnDelete = makeText("删除", 12, "#FF6B6B");
        btnDelete.setPadding(0, dp(10), 0, 0);
        btnDelete.setOnClickListener(v -> {
            entries.remove(entry);
            saveEntries();
            renderDiaryList();
            Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
        });
        card.addView(btnDelete);

        return card;
    }

    private void showAddDiaryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("添加运动日记");

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(16), dp(24), dp(8));

        // Sport type selector
        TextView typeLabel = makeText("运动类型", 14, "#48484A");
        container.addView(typeLabel);

        final String[] sportTypes = {"篮球", "羽毛球", "游泳", "跑步", "瑜伽", "健身", "乒乓球", "网球", "足球", "其他"};
        final String[] selectedType = {sportTypes[0]};

        LinearLayout typeRow = new LinearLayout(this);
        typeRow.setOrientation(LinearLayout.HORIZONTAL);
        typeRow.setPadding(0, dp(8), 0, dp(16));

        for (int i = 0; i < Math.min(4, sportTypes.length); i++) {
            final String type = sportTypes[i];
            TextView chip = makeText(type, 12, "#6C63FF");
            chip.setBackgroundColor(Color.parseColor("#F0EFFF"));
            chip.setPadding(dp(10), dp(6), dp(10), dp(6));
            LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            chipParams.setMargins(0, 0, dp(8), 0);
            chip.setLayoutParams(chipParams);
            chip.setOnClickListener(v -> {
                selectedType[0] = type;
                // Visual feedback — reset all chips
                for (int j = 0; j < typeRow.getChildCount(); j++) {
                    View child = typeRow.getChildAt(j);
                    if (child instanceof TextView) {
                        ((TextView) child).setTextColor(Color.parseColor("#6C63FF"));
                        child.setBackgroundColor(Color.parseColor("#F0EFFF"));
                    }
                }
                chip.setTextColor(Color.WHITE);
                chip.setBackgroundColor(Color.parseColor("#6C63FF"));
            });
            if (i == 0) {
                chip.setTextColor(Color.WHITE);
                chip.setBackgroundColor(Color.parseColor("#6C63FF"));
            }
            typeRow.addView(chip);
        }
        container.addView(typeRow);

        // Duration input
        TextView durLabel = makeText("运动时长（分钟）", 14, "#48484A");
        container.addView(durLabel);
        final EditText etDuration = new EditText(this);
        etDuration.setHint("例如：60");
        etDuration.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etDuration.setPadding(dp(12), dp(10), dp(12), dp(10));
        etDuration.setBackgroundColor(Color.parseColor("#F8F9FA"));
        LinearLayout.LayoutParams durParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        durParams.setMargins(0, dp(8), 0, dp(16));
        etDuration.setLayoutParams(durParams);
        container.addView(etDuration);

        // Calories input
        TextView calLabel = makeText("消耗热量（kcal）", 14, "#48484A");
        container.addView(calLabel);
        final EditText etCalories = new EditText(this);
        etCalories.setHint("例如：300");
        etCalories.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etCalories.setPadding(dp(12), dp(10), dp(12), dp(10));
        etCalories.setBackgroundColor(Color.parseColor("#F8F9FA"));
        LinearLayout.LayoutParams calParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        calParams.setMargins(0, dp(8), 0, dp(16));
        etCalories.setLayoutParams(calParams);
        container.addView(etCalories);

        // Note input
        TextView noteLabel = makeText("备注", 14, "#48484A");
        container.addView(noteLabel);
        final EditText etNote = new EditText(this);
        etNote.setHint("记录今天的运动感受...");
        etNote.setPadding(dp(12), dp(10), dp(12), dp(10));
        etNote.setBackgroundColor(Color.parseColor("#F8F9FA"));
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteParams.setMargins(0, dp(8), 0, 0);
        etNote.setLayoutParams(noteParams);
        container.addView(etNote);

        builder.setView(container);

        builder.setPositiveButton("保存", (dialog, which) -> {
            String durStr = etDuration.getText().toString().trim();
            String calStr = etCalories.getText().toString().trim();
            String note = etNote.getText().toString().trim();

            if (durStr.isEmpty()) {
                Toast.makeText(this, "请输入运动时长", Toast.LENGTH_SHORT).show();
                return;
            }

            DiaryEntry entry = new DiaryEntry();
            entry.date = dateFormat.format(new Date());
            entry.sportType = selectedType[0];
            entry.duration = Integer.parseInt(durStr);
            entry.calories = calStr.isEmpty() ? 0 : Integer.parseInt(calStr);
            entry.note = note;

            entries.add(0, entry);
            saveEntries();
            renderDiaryList();
            Toast.makeText(this, "添加成功！", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("取消", null);
        builder.show();
    }

    private TextView makeText(String text, int sp, String color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(Color.parseColor(color));
        return tv;
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private static class DiaryEntry {
        String date;
        String sportType;
        int duration;
        String note;
        int calories;
    }
}
