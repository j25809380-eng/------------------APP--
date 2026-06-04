package com.example.sportsvenuebooking.view.profile;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.repository.LocalJsonDataSource;
import com.example.sportsvenuebooking.utils.VenueImageResolver;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.example.sportsvenuebooking.view.venue.VenueDetailActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

public class FavoriteVenueActivity extends BaseActivity<Object> {

    private LinearLayout llFavoriteList;
    private TextView tvEmptyHint;
    private SessionManager sessionManager;
    private LocalJsonDataSource dataSource;
    private final List<String> favoriteIds = new ArrayList<>();

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_favorite_venue; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        llFavoriteList = findViewById(R.id.ll_favorite_list);
        tvEmptyHint = findViewById(R.id.tv_empty_hint);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void initData() {
        sessionManager = AppApplication.getInstance().getSessionManager();
        dataSource = AppApplication.getInstance().getDataSource();
        loadFavorites();
        renderFavorites();
    }

    private void loadFavorites() {
        favoriteIds.clear();
        if (sessionManager == null) return;
        try {
            JSONArray arr = new JSONArray(sessionManager.getFavoriteVenuesJson());
            for (int i = 0; i < arr.length(); i++) {
                String id = arr.optString(i, null);
                if (id != null && !id.trim().isEmpty()) favoriteIds.add(id);
            }
        } catch (Exception ignored) {}
    }

    private void saveFavorites() {
        if (sessionManager == null) return;
        JSONArray arr = new JSONArray();
        for (String id : favoriteIds) arr.put(id);
        sessionManager.saveFavoriteVenuesJson(arr.toString());
    }

    private void renderFavorites() {
        llFavoriteList.removeAllViews();
        List<Venue> venues = dataSource != null ? dataSource.getVenues() : null;

        List<Venue> favorited = new ArrayList<>();
        if (venues != null) {
            for (Venue v : venues) {
                if (v != null && favoriteIds.contains(v.getId())) {
                    favorited.add(v);
                }
            }
        }

        if (favorited.isEmpty()) {
            tvEmptyHint.setVisibility(View.VISIBLE);
            llFavoriteList.setVisibility(View.GONE);
            return;
        }

        tvEmptyHint.setVisibility(View.GONE);
        llFavoriteList.setVisibility(View.VISIBLE);

        for (Venue venue : favorited) {
            llFavoriteList.addView(createVenueCard(venue));
        }
    }

    private View createVenueCard(Venue venue) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        card.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(params);

        // Venue image
        ImageView cover = new ImageView(this);
        cover.setLayoutParams(new LinearLayout.LayoutParams(dp(80), dp(70)));
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        int coverRes = VenueImageResolver.resolvePrimaryImageResId(this, venue);
        cover.setImageResource(coverRes != 0 ? coverRes : R.drawable.placeholder_venue);
        card.addView(cover);

        // Info section
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(12), 0, dp(8), 0);
        info.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = makeText(venue.getName(), 16, "#1D1D1F");
        name.setTypeface(Typeface.DEFAULT_BOLD);
        info.addView(name);

        String meta = venue.getType() != null ? venue.getType().getDisplayName() : "";
        if (venue.getOpenTime() != null) {
            meta += (meta.isEmpty() ? "" : " · ") + venue.getOpenTime() + "-" + venue.getCloseTime();
        }
        TextView metaView = makeText(meta, 12, "#86868B");
        metaView.setPadding(0, dp(4), 0, 0);
        info.addView(metaView);

        if (venue.getAddress() != null) {
            TextView addr = makeText(venue.getAddress(), 12, "#AEAEB2");
            addr.setPadding(0, dp(4), 0, 0);
            addr.setMaxLines(1);
            info.addView(addr);
        }

        card.addView(info);

        // Unfavorite button
        TextView btnUnfav = makeText("取消收藏", 12, "#FF6B6B");
        btnUnfav.setBackgroundColor(Color.parseColor("#FFF0EE"));
        btnUnfav.setPadding(dp(12), dp(8), dp(12), dp(8));
        btnUnfav.setGravity(Gravity.CENTER);
        btnUnfav.setOnClickListener(v -> {
            favoriteIds.remove(venue.getId());
            saveFavorites();
            Toast.makeText(this, "已取消收藏", Toast.LENGTH_SHORT).show();
            renderFavorites();
        });
        card.addView(btnUnfav);

        // Click card to go to detail
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, VenueDetailActivity.class);
            intent.putExtra("venueId", venue.getId());
            startActivity(intent);
        });

        return card;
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
