package com.example.sportsvenuebooking.view.profile;

import android.content.Intent;
import android.net.Uri;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.view.BaseActivity;

public class AboutActivity extends BaseActivity<Object> {

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_about; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());

        TextView tvVersion = findViewById(R.id.tv_version);
        if (tvVersion != null) {
            tvVersion.setText("版本 1.0.0 (Build 20250601)");
        }
    }

    @Override
    protected void initData() {}
}
