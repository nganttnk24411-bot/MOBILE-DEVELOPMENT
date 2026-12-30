package com.example.talent_k24411t;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class AboutActivity extends AppCompatActivity {

    private View layoutCover;
    private View btnBack;
    private MaterialCardView cardAvatar;
    private View layoutIdentity;
    private MaterialCardView statCardMssv;
    private MaterialCardView statCardDob;
    private MaterialCardView statCardGender;
    private MaterialCardView cardPersonalInfo;
    private MaterialCardView cardBio;
    private MaterialButton btnBackBottom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_about);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupEvents();
        playEntranceAnimations();
    }

    private void bindViews() {
        layoutCover = findViewById(R.id.layoutCover);
        btnBack = findViewById(R.id.btnBack);
        cardAvatar = findViewById(R.id.cardAvatar);
        layoutIdentity = findViewById(R.id.layoutIdentity);
        statCardMssv = findViewById(R.id.statCardMssv);
        statCardDob = findViewById(R.id.statCardDob);
        statCardGender = findViewById(R.id.statCardGender);
        cardPersonalInfo = findViewById(R.id.cardPersonalInfo);
        cardBio = findViewById(R.id.cardBio);
        btnBackBottom = findViewById(R.id.btnBackBottom);
    }

    private void setupEvents() {
        View.OnClickListener closeListener = v -> finish();
        btnBack.setOnClickListener(closeListener);
        btnBackBottom.setOnClickListener(closeListener);

        // Tap avatar to view full portrait photo
        cardAvatar.setOnClickListener(v -> {
            animateBounce(v);
            showFullPhotoDialog();
        });

        // Subtle tactile bounce on stat cards
        View.OnClickListener bounceListener = this::animateBounce;
        statCardMssv.setOnClickListener(bounceListener);
        statCardDob.setOnClickListener(bounceListener);
        statCardGender.setOnClickListener(bounceListener);
    }

    private void playEntranceAnimations() {
        // Cover banner fade-in
        layoutCover.setAlpha(0f);
        layoutCover.setTranslationY(-24f);
        layoutCover.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Avatar overshoot pop-in
        cardAvatar.setScaleX(0.6f);
        cardAvatar.setScaleY(0.6f);
        cardAvatar.setAlpha(0f);
        cardAvatar.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setStartDelay(120)
                .setDuration(520)
                .setInterpolator(new OvershootInterpolator(1.3f))
                .start();

        // Name & badge fade-up
        animateStaggeredCard(layoutIdentity, 200);

        // Staggered stat cards
        animateStaggeredCard(statCardMssv, 260);
        animateStaggeredCard(statCardDob, 320);
        animateStaggeredCard(statCardGender, 380);

        // Info & Bio cards slide up smoothly without initial flash
        animateStaggeredCard(cardPersonalInfo, 340);
        animateStaggeredCard(cardBio, 440);
    }

    private void animateStaggeredCard(View view, long delayMs) {
        view.setAlpha(0f);
        view.setTranslationY(28f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(380)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void animateBounce(View view) {
        view.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(80)
                .withEndAction(() -> {
                    if (!isFinishing()) {
                        view.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(120)
                                .start();
                    }
                })
                .start();
    }

    private void showFullPhotoDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        ImageView fullImage = new ImageView(this);
        fullImage.setImageResource(R.drawable.avatar_ngan);
        fullImage.setAdjustViewBounds(true);
        fullImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        fullImage.setPadding(24, 24, 24, 24);
        fullImage.setOnClickListener(v -> dialog.dismiss());

        dialog.setContentView(fullImage);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#CC000000")));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (layoutCover != null) layoutCover.animate().cancel();
        if (cardAvatar != null) cardAvatar.animate().cancel();
        if (layoutIdentity != null) layoutIdentity.animate().cancel();
        if (statCardMssv != null) statCardMssv.animate().cancel();
        if (statCardDob != null) statCardDob.animate().cancel();
        if (statCardGender != null) statCardGender.animate().cancel();
        if (cardPersonalInfo != null) cardPersonalInfo.animate().cancel();
        if (cardBio != null) cardBio.animate().cancel();
    }
}
