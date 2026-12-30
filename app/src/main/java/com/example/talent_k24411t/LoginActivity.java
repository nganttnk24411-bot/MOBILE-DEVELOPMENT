package com.example.talent_k24411t;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private LinearLayout layoutHeader;
    private FrameLayout logoContainer;
    private MaterialCardView cardLogin;
    private TextView tvFooter;

    private TextInputLayout tilUserName;
    private TextInputLayout tilPassword;
    private TextInputEditText edtUserName;
    private TextInputEditText edtPassword;
    private TextView tvForgotPassword;

    private MaterialButton btnLogin;
    private MaterialButton btnClose;
    private CircularProgressIndicator progressLogin;

    private ObjectAnimator logoPulseAnimator;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isLoggingIn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
        addEvents();
        playEntranceAnimations();
    }

    private void addViews() {
        layoutHeader = findViewById(R.id.layoutHeader);
        logoContainer = findViewById(R.id.logoContainer);
        cardLogin = findViewById(R.id.cardLogin);
        tvFooter = findViewById(R.id.tvFooter);

        tilUserName = findViewById(R.id.tilUserName);
        tilPassword = findViewById(R.id.tilPassword);
        edtUserName = findViewById(R.id.edtUserName);
        edtPassword = findViewById(R.id.edtPassword);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnClose = findViewById(R.id.btnClose);
        progressLogin = findViewById(R.id.progressLogin);
    }

    private void addEvents() {
        // Clear inline errors as user types
        edtUserName.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                tilUserName.setError(null);
            }
        });

        edtPassword.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                tilPassword.setError(null);
            }
        });

        // Allow keyboard Done action to submit
        edtPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                processLogin();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> {
            animateButtonPress(v);
            processLogin();
        });

        btnClose.setOnClickListener(v -> {
            animateButtonPress(v);
            cardLogin.animate()
                    .alpha(0f)
                    .translationY(40f)
                    .setDuration(200)
                    .withEndAction(this::finish)
                    .start();
        });

        tvForgotPassword.setOnClickListener(v ->
                Snackbar.make(findViewById(R.id.main),
                        "Please contact your administrator to reset your password.",
                        Snackbar.LENGTH_SHORT).show()
        );
    }

    private void playEntranceAnimations() {
        // Header fade in
        layoutHeader.setAlpha(0f);
        layoutHeader.setTranslationY(-30f);
        layoutHeader.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Logo overshoot pop-in + gentle floating pulse
        logoContainer.setScaleX(0.5f);
        logoContainer.setScaleY(0.5f);
        logoContainer.setAlpha(0f);
        logoContainer.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setStartDelay(150)
                .setDuration(500)
                .setInterpolator(new OvershootInterpolator(1.4f))
                .withEndAction(this::startLogoFloatingAnimation)
                .start();

        // Card slide-up fade-in
        Animation slideUpFade = AnimationUtils.loadAnimation(this, R.anim.anim_slide_up_fade);
        slideUpFade.setStartOffset(120);
        cardLogin.startAnimation(slideUpFade);

        // Footer delayed fade-in
        tvFooter.setAlpha(0f);
        tvFooter.animate()
                .alpha(1f)
                .setStartDelay(450)
                .setDuration(400)
                .start();
    }

    private void startLogoFloatingAnimation() {
        logoPulseAnimator = ObjectAnimator.ofFloat(logoContainer, View.TRANSLATION_Y, 0f, -8f);
        logoPulseAnimator.setDuration(1800);
        logoPulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        logoPulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
        logoPulseAnimator.start();
    }

    private void animateButtonPress(View view) {
        view.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(80)
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start())
                .start();
    }

    private void processLogin() {
        if (isLoggingIn) return;
        hideKeyboard();

        String userName = edtUserName.getText() != null
                ? edtUserName.getText().toString().trim() : "";
        String password = edtPassword.getText() != null
                ? edtPassword.getText().toString().trim() : "";

        Animation shakeAnim = AnimationUtils.loadAnimation(this, R.anim.anim_shake);
        boolean isValid = true;

        if (userName.isEmpty()) {
            tilUserName.setError("Please enter your username");
            tilUserName.startAnimation(shakeAnim);
            isValid = false;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Please enter your password");
            tilPassword.startAnimation(shakeAnim);
            isValid = false;
        } else if (password.length() < 4) {
            tilPassword.setError("Password must be at least 4 characters");
            tilPassword.startAnimation(shakeAnim);
            isValid = false;
        }

        if (!isValid) return;

        // Smooth loading state before transitioning
        setLoadingState(true);
        handler.postDelayed(() -> {
            setLoadingState(false);
            Toast.makeText(this, "Welcome, " + userName + "!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }, 650);
    }

    private void setLoadingState(boolean loading) {
        isLoggingIn = loading;
        btnLogin.setEnabled(!loading);
        btnClose.setEnabled(!loading);
        edtUserName.setEnabled(!loading);
        edtPassword.setEnabled(!loading);
        btnLogin.setText(loading ? "" : "Login");
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
            currentFocus.clearFocus();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (logoPulseAnimator != null) {
            logoPulseAnimator.cancel();
        }
        handler.removeCallbacksAndMessages(null);
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}
