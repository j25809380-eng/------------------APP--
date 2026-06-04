package com.example.sportsvenuebooking.view.profile;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.view.BaseActivity;

public class ContactActivity extends BaseActivity<Object> {

    @Override
    protected Object createPresenter() { return new Object(); }

    @Override
    protected int getLayoutResId() { return R.layout.activity_contact; }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());

        findViewById(R.id.item_phone).setOnClickListener(v -> callPhone("4008886666"));
        findViewById(R.id.item_wechat).setOnClickListener(v ->
                Toast.makeText(this, "已复制微信号：SportsVenueCS", Toast.LENGTH_SHORT).show());
        findViewById(R.id.item_email).setOnClickListener(v -> sendEmail("support@sportsvenue.cn"));
        findViewById(R.id.item_feedback).setOnClickListener(v -> showFeedbackDialog());
        findViewById(R.id.item_faq).setOnClickListener(v -> showFaqDialog());
    }

    @Override
    protected void initData() {}

    private void callPhone(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }

    private void sendEmail(String email) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + email));
        intent.putExtra(Intent.EXTRA_SUBJECT, "体育场馆预约 - 用户反馈");
        startActivity(Intent.createChooser(intent, "选择邮件应用"));
    }

    private void showFeedbackDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("意见反馈");

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(16), dp(24), dp(8));

        TextView label = new TextView(this);
        label.setText("请描述你的问题或建议：");
        label.setTextSize(14);
        label.setTextColor(Color.parseColor("#48484A"));
        container.addView(label);

        final EditText etFeedback = new EditText(this);
        etFeedback.setHint("输入你的反馈内容...");
        etFeedback.setMinLines(4);
        etFeedback.setPadding(dp(12), dp(10), dp(12), dp(10));
        etFeedback.setBackgroundColor(Color.parseColor("#F8F9FA"));
        etFeedback.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(12), 0, 0);
        etFeedback.setLayoutParams(params);
        container.addView(etFeedback);

        builder.setView(container);
        builder.setPositiveButton("提交", (dialog, which) -> {
            String feedback = etFeedback.getText().toString().trim();
            if (feedback.isEmpty()) {
                Toast.makeText(this, "请输入反馈内容", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "感谢你的反馈，我们会认真处理！", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    private void showFaqDialog() {
        new AlertDialog.Builder(this)
                .setTitle("常见问题")
                .setMessage("1. 如何预约场馆？\n在首页或场馆列表选择场馆，选择时段后确认预约即可。\n\n"
                        + "2. 如何支付？\n目前支持微信支付和支付宝支付。\n\n"
                        + "3. 如何取消预约？\n在「我的预约」中选择对应订单，点击取消即可。\n\n"
                        + "4. 退款多久到账？\n取消预约后，退款将在1-3个工作日内原路返回。\n\n"
                        + "5. 如何领取优惠券？\n在首页「惠民礼包」或「我的」→「优惠券」中领取。")
                .setPositiveButton("知道了", null)
                .show();
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
