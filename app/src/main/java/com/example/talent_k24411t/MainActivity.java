package com.example.talent_k24411t;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final float DEFAULT_HEIGHT_CM = 170f;
    private static final float DEFAULT_WEIGHT_KG = 65f;
    private static final float MIN_BMI_SCALE = 12f;
    private static final float MAX_BMI_SCALE = 40f;

    private MaterialCardView cardMale;
    private MaterialCardView cardFemale;
    private ImageView ivMale;
    private ImageView ivFemale;
    private TextView tvMale;
    private TextView tvFemale;

    private TextInputLayout tilHeight;
    private TextInputLayout tilWeight;
    private TextInputEditText etHeight;
    private TextInputEditText etWeight;
    private Slider sliderHeight;
    private Slider sliderWeight;

    private MaterialButton btnCalculate;
    private MaterialButton btnReset;
    private MaterialCardView btnAbout;

    private MaterialCardView cardResult;
    private TextView tvBmiValue;
    private TextView tvBmiCategory;
    private TextView tvHealthyRange;
    private TextView tvBmiAdvice;
    private FrameLayout bmiScaleContainer;
    private View viewBmiIndicator;

    private boolean isMaleSelected = true;
    private boolean isUpdatingFromSlider = false;
    private boolean isUpdatingFromText = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupGenderSelection();
        setupSlidersAndInputs();
        setupButtons();

        // Render initial default BMI once the scale view has been measured
        bmiScaleContainer.post(() -> calculateAndDisplayBmi(false));
    }

    private void bindViews() {
        cardMale = findViewById(R.id.cardMale);
        cardFemale = findViewById(R.id.cardFemale);
        ivMale = findViewById(R.id.ivMale);
        ivFemale = findViewById(R.id.ivFemale);
        tvMale = findViewById(R.id.tvMale);
        tvFemale = findViewById(R.id.tvFemale);

        tilHeight = findViewById(R.id.tilHeight);
        tilWeight = findViewById(R.id.tilWeight);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        sliderHeight = findViewById(R.id.sliderHeight);
        sliderWeight = findViewById(R.id.sliderWeight);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        btnAbout = findViewById(R.id.btnAbout);

        cardResult = findViewById(R.id.cardResult);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvBmiCategory = findViewById(R.id.tvBmiCategory);
        tvHealthyRange = findViewById(R.id.tvHealthyRange);
        tvBmiAdvice = findViewById(R.id.tvBmiAdvice);
        bmiScaleContainer = findViewById(R.id.bmiScaleContainer);
        viewBmiIndicator = findViewById(R.id.viewBmiIndicator);
    }

    private void setupGenderSelection() {
        cardMale.setOnClickListener(v -> {
            isMaleSelected = true;
            updateGenderCards();
        });

        cardFemale.setOnClickListener(v -> {
            isMaleSelected = false;
            updateGenderCards();
        });

        updateGenderCards();
    }

    private void updateGenderCards() {
        int primary = ContextCompat.getColor(this, R.color.bmi_primary);
        int primarySubtle = ContextCompat.getColor(this, R.color.bmi_primary_subtle);
        int surface = ContextCompat.getColor(this, R.color.bmi_surface);
        int stroke = ContextCompat.getColor(this, R.color.bmi_stroke);
        int secondaryText = ContextCompat.getColor(this, R.color.bmi_text_secondary);

        int selectedStrokePx = dpToPx(2);
        int defaultStrokePx = dpToPx(1);

        // Male card styling
        cardMale.setCardBackgroundColor(isMaleSelected ? primarySubtle : surface);
        cardMale.setStrokeColor(isMaleSelected ? primary : stroke);
        cardMale.setStrokeWidth(isMaleSelected ? selectedStrokePx : defaultStrokePx);
        ivMale.setImageTintList(ColorStateList.valueOf(isMaleSelected ? primary : secondaryText));
        tvMale.setTextColor(isMaleSelected ? primary : secondaryText);

        // Female card styling
        cardFemale.setCardBackgroundColor(!isMaleSelected ? primarySubtle : surface);
        cardFemale.setStrokeColor(!isMaleSelected ? primary : stroke);
        cardFemale.setStrokeWidth(!isMaleSelected ? selectedStrokePx : defaultStrokePx);
        ivFemale.setImageTintList(ColorStateList.valueOf(!isMaleSelected ? primary : secondaryText));
        tvFemale.setTextColor(!isMaleSelected ? primary : secondaryText);
    }

    private void setupSlidersAndInputs() {
        sliderHeight.addOnChangeListener((slider, value, fromUser) -> {
            if (isUpdatingFromText) return;
            isUpdatingFromSlider = true;
            tilHeight.setError(null);
            etHeight.setText(String.format(Locale.US, "%.0f", value));
            isUpdatingFromSlider = false;
        });

        sliderWeight.addOnChangeListener((slider, value, fromUser) -> {
            if (isUpdatingFromText) return;
            isUpdatingFromSlider = true;
            tilWeight.setError(null);
            String formatted = (value % 1 == 0)
                    ? String.format(Locale.US, "%.0f", value)
                    : String.format(Locale.US, "%.1f", value);
            etWeight.setText(formatted);
            isUpdatingFromSlider = false;
        });

        etHeight.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdatingFromSlider) return;
                tilHeight.setError(null);
                Float val = parseFloatOrNull(s.toString());
                if (val != null) {
                    isUpdatingFromText = true;
                    float clamped = Math.max(sliderHeight.getValueFrom(),
                            Math.min(sliderHeight.getValueTo(), Math.round(val)));
                    sliderHeight.setValue(clamped);
                    isUpdatingFromText = false;
                }
            }
        });

        etWeight.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdatingFromSlider) return;
                tilWeight.setError(null);
                Float val = parseFloatOrNull(s.toString());
                if (val != null) {
                    isUpdatingFromText = true;
                    float stepped = Math.round(val * 2f) / 2f;
                    float clamped = Math.max(sliderWeight.getValueFrom(),
                            Math.min(sliderWeight.getValueTo(), stepped));
                    sliderWeight.setValue(clamped);
                    isUpdatingFromText = false;
                }
            }
        });
    }

    private void setupButtons() {
        btnCalculate.setOnClickListener(v -> {
            hideKeyboard();
            calculateAndDisplayBmi(true);
        });

        btnReset.setOnClickListener(v -> {
            hideKeyboard();
            resetInputs();
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    private void calculateAndDisplayBmi(boolean animate) {
        String heightStr = etHeight.getText() != null ? etHeight.getText().toString().trim() : "";
        String weightStr = etWeight.getText() != null ? etWeight.getText().toString().trim() : "";

        Float heightCm = parseFloatOrNull(heightStr);
        Float weightKg = parseFloatOrNull(weightStr);

        boolean valid = true;
        if (heightCm == null || heightCm < 50f || heightCm > 250f) {
            tilHeight.setError(getString(R.string.error_invalid_height));
            valid = false;
        } else {
            tilHeight.setError(null);
        }

        if (weightKg == null || weightKg < 10f || weightKg > 300f) {
            tilWeight.setError(getString(R.string.error_invalid_weight));
            valid = false;
        } else {
            tilWeight.setError(null);
        }

        if (!valid) return;

        float heightM = heightCm / 100f;
        float bmi = weightKg / (heightM * heightM);

        // Healthy weight range for the user's height (BMI 18.5 to 24.9)
        float minHealthyKg = 18.5f * heightM * heightM;
        float maxHealthyKg = 24.9f * heightM * heightM;

        int statusColorRes;
        int badgeBgColorRes;
        int categoryTextRes;
        int adviceTextRes;

        if (bmi < 18.5f) {
            statusColorRes = R.color.bmi_underweight;
            badgeBgColorRes = R.color.bmi_underweight_bg;
            categoryTextRes = R.string.bmi_underweight;
            adviceTextRes = R.string.advice_underweight;
        } else if (bmi < 25.0f) {
            statusColorRes = R.color.bmi_normal;
            badgeBgColorRes = R.color.bmi_normal_bg;
            categoryTextRes = R.string.bmi_normal;
            adviceTextRes = R.string.advice_normal;
        } else if (bmi < 30.0f) {
            statusColorRes = R.color.bmi_overweight;
            badgeBgColorRes = R.color.bmi_overweight_bg;
            categoryTextRes = R.string.bmi_overweight;
            adviceTextRes = R.string.advice_overweight;
        } else {
            statusColorRes = R.color.bmi_obese;
            badgeBgColorRes = R.color.bmi_obese_bg;
            categoryTextRes = R.string.bmi_obese;
            adviceTextRes = R.string.advice_obese;
        }

        int statusColor = ContextCompat.getColor(this, statusColorRes);
        int badgeBgColor = ContextCompat.getColor(this, badgeBgColorRes);

        tvBmiValue.setText(String.format(Locale.US, "%.1f", bmi));
        tvBmiValue.setTextColor(statusColor);

        tvBmiCategory.setText(categoryTextRes);
        tvBmiCategory.setTextColor(statusColor);
        if (tvBmiCategory.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) tvBmiCategory.getBackground().mutate()).setColor(badgeBgColor);
        }

        tvHealthyRange.setText(String.format(Locale.US, "%.1f – %.1f kg", minHealthyKg, maxHealthyKg));
        tvBmiAdvice.setText(adviceTextRes);

        updateBmiScaleIndicator(bmi, animate);

        if (animate) {
            cardResult.animate()
                    .scaleX(0.97f)
                    .scaleY(0.97f)
                    .setDuration(90)
                    .withEndAction(() -> cardResult.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(140)
                            .start())
                    .start();
        }
    }

    private void updateBmiScaleIndicator(float bmi, boolean animate) {
        int containerWidth = bmiScaleContainer.getWidth();
        int indicatorWidth = viewBmiIndicator.getWidth();
        if (containerWidth <= 0) return;

        float clampedBmi = Math.max(MIN_BMI_SCALE, Math.min(MAX_BMI_SCALE, bmi));
        float fraction = (clampedBmi - MIN_BMI_SCALE) / (MAX_BMI_SCALE - MIN_BMI_SCALE);
        float maxTranslation = Math.max(0, containerWidth - indicatorWidth);
        float targetX = fraction * maxTranslation;

        if (animate) {
            viewBmiIndicator.animate()
                    .translationX(targetX)
                    .setDuration(350)
                    .start();
        } else {
            viewBmiIndicator.setTranslationX(targetX);
        }
    }

    private void resetInputs() {
        isMaleSelected = true;
        updateGenderCards();

        tilHeight.setError(null);
        tilWeight.setError(null);

        isUpdatingFromSlider = true;
        sliderHeight.setValue(DEFAULT_HEIGHT_CM);
        sliderWeight.setValue(DEFAULT_WEIGHT_KG);
        etHeight.setText(String.format(Locale.US, "%.0f", DEFAULT_HEIGHT_CM));
        etWeight.setText(String.format(Locale.US, "%.0f", DEFAULT_WEIGHT_KG));
        isUpdatingFromSlider = false;

        calculateAndDisplayBmi(true);
    }

    private Float parseFloatOrNull(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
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

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}
