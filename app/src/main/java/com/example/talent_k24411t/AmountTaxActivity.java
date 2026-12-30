package com.example.talent_k24411t;

import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class AmountTaxActivity extends AppCompatActivity {

    // Luật Thuế TNCN số 109/2025/QH15 (áp dụng từ 2026) — đơn vị: triệu đồng/tháng
    private static final double PERSONAL_DEDUCTION_2026 = 15.5;
    private static final double DEPENDENT_DEDUCTION_2026 = 6.2;

    // Tỷ lệ bảo hiểm bắt buộc người lao động đóng (10.5%)
    private static final double RATE_SI = 0.08;   // BHXH 8%
    private static final double RATE_HI = 0.015;  // BHYT 1.5%
    private static final double RATE_UI = 0.01;   // BHTN 1%

    // Trần lương đóng BHXH & BHYT từ 01/07/2026 = 20 × 2.53 triệu (NĐ 161/2026/NĐ-CP)
    private static final double CAP_SI_HI_2026 = 50.6;

    // Trần lương đóng BHTN năm 2026 = 20 × lương tối thiểu vùng (NĐ 293/2025/NĐ-CP)
    private static final double CAP_UI_REGION_1 = 106.2; // Vùng I
    private static final double CAP_UI_REGION_2 = 94.6;  // Vùng II
    private static final double CAP_UI_REGION_3 = 82.8;  // Vùng III
    private static final double CAP_UI_REGION_4 = 74.0;  // Vùng IV

    private TextInputLayout tilSalary;
    private TextInputEditText edtSalary;
    private View btnToggleFullOptions;
    private TextView txtToggleArrow;
    private LinearLayout layoutFullOptions;
    private TextInputEditText edtDependents;
    private TextInputEditText edtCharity;
    private TextInputEditText edtInsuranceSalary;
    private MaterialCheckBox chkApplyInsurance;
    private LinearLayout layoutInsuranceOptions;
    private RadioGroup rgRegion;

    private LinearLayout layoutResults;
    private TextView txtNetSalary;
    private TextView txtTaxAmount;

    private MaterialCardView cardBreakdown;
    private TextView txtModeBadge;
    private TextView txtSiValue;
    private TextView txtHiValue;
    private TextView txtUiValue;
    private TextView txtTotalInsuranceValue;
    private TextView txtPersonalDedValue;
    private TextView txtDependentDedValue;
    private TextView txtCharityDedValue;
    private TextView txtTaxableIncomeValue;

    private MaterialButton btnTaxSimple;
    private MaterialButton btnTaxFull;
    private MaterialButton btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
        addEvents();
    }

    private void addViews() {
        tilSalary = findViewById(R.id.tilSalary);
        edtSalary = findViewById(R.id.edtSalary);
        btnToggleFullOptions = findViewById(R.id.btnToggleFullOptions);
        txtToggleArrow = findViewById(R.id.txtToggleArrow);
        layoutFullOptions = findViewById(R.id.layoutFullOptions);
        edtDependents = findViewById(R.id.edtDependents);
        edtCharity = findViewById(R.id.edtCharity);
        edtInsuranceSalary = findViewById(R.id.edtInsuranceSalary);
        chkApplyInsurance = findViewById(R.id.chkApplyInsurance);
        layoutInsuranceOptions = findViewById(R.id.layoutInsuranceOptions);
        rgRegion = findViewById(R.id.rgRegion);

        layoutResults = findViewById(R.id.layoutResults);
        txtNetSalary = findViewById(R.id.txtNetSalary);
        txtTaxAmount = findViewById(R.id.txtTaxAmount);

        cardBreakdown = findViewById(R.id.cardBreakdown);
        txtModeBadge = findViewById(R.id.txtModeBadge);
        txtSiValue = findViewById(R.id.txtSiValue);
        txtHiValue = findViewById(R.id.txtHiValue);
        txtUiValue = findViewById(R.id.txtUiValue);
        txtTotalInsuranceValue = findViewById(R.id.txtTotalInsuranceValue);
        txtPersonalDedValue = findViewById(R.id.txtPersonalDedValue);
        txtDependentDedValue = findViewById(R.id.txtDependentDedValue);
        txtCharityDedValue = findViewById(R.id.txtCharityDedValue);
        txtTaxableIncomeValue = findViewById(R.id.txtTaxableIncomeValue);

        btnTaxSimple = findViewById(R.id.btnTaxSimple);
        btnTaxFull = findViewById(R.id.btnTaxFull);
        btnClose = findViewById(R.id.btnClose);
    }

    // Event Type 2: Anonymous Listener (Slide 5)
    private void addEvents() {
        btnToggleFullOptions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setFullOptionsExpanded(layoutFullOptions.getVisibility() != View.VISIBLE);
            }
        });

        chkApplyInsurance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                layoutInsuranceOptions.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            }
        });

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showExitConfirmDialog();
            }
        });
    }

    private void showExitConfirmDialog() {
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.str_confirm_exit_title)
                .setMessage(R.string.str_confirm_exit_message)
                .setPositiveButton(R.string.str_yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        finish();
                    }
                })
                .setNegativeButton(R.string.str_no, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                    }
                })
                .create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void setFullOptionsExpanded(boolean expanded) {
        layoutFullOptions.setVisibility(expanded ? View.VISIBLE : View.GONE);
        txtToggleArrow.setText(expanded ? "▴" : "▾");
    }

    private void updateSelectedModeButton(MaterialButton selectedBtn, MaterialButton unselectedBtn) {
        int accent = ContextCompat.getColor(this, R.color.soft_pink_accent);
        int white = ContextCompat.getColor(this, R.color.my_white);
        int surface = ContextCompat.getColor(this, R.color.soft_surface);
        int strokePx = Math.round(1.5f * getResources().getDisplayMetrics().density);

        // Active button: filled rose pink, white text, scales slightly larger
        selectedBtn.setBackgroundTintList(ColorStateList.valueOf(accent));
        selectedBtn.setTextColor(white);
        selectedBtn.setStrokeWidth(0);
        selectedBtn.animate()
                .scaleX(1.05f)
                .scaleY(1.08f)
                .setDuration(180)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();

        // Inactive button: outlined white/soft surface, pink text, slightly smaller
        unselectedBtn.setBackgroundTintList(ColorStateList.valueOf(surface));
        unselectedBtn.setTextColor(accent);
        unselectedBtn.setStrokeWidth(strokePx);
        unselectedBtn.setStrokeColor(ColorStateList.valueOf(accent));
        unselectedBtn.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(160)
                .start();
    }

    // Event Type 1: Onclick XML for btnTaxSimple (android:onClick="doTaxSimple")
    public void doTaxSimple(View view) {
        hideKeyboard();
        updateSelectedModeButton(btnTaxSimple, btnTaxFull);
        Double salary = parseSalaryInput();
        if (salary == null) return;

        setFullOptionsExpanded(false);
        cardBreakdown.setVisibility(View.GONE);

        double taxAmount = calculateTaxSimple2026(salary);
        double netSalary = salary - taxAmount;

        String unit = getString(R.string.str_unit_million);
        txtNetSalary.setText(formatMoney(netSalary, unit));
        txtTaxAmount.setText(formatMoney(taxAmount, unit));
        pulseResults();
    }

    // Event Type 1: Onclick XML for btnTaxFull (android:onClick="doTaxFull")
    public void doTaxFull(View view) {
        hideKeyboard();
        updateSelectedModeButton(btnTaxFull, btnTaxSimple);
        Double salary = parseSalaryInput();
        if (salary == null) return;

        setFullOptionsExpanded(true);

        int dependents = parseNonNegativeInt(getText(edtDependents));
        double charity = parseNonNegativeDouble(getText(edtCharity));

        double si = 0;
        double hi = 0;
        double ui = 0;

        if (chkApplyInsurance.isChecked()) {
            String customInsStr = getText(edtInsuranceSalary);
            double insBase = customInsStr.isEmpty() ? salary : parseNonNegativeDouble(customInsStr);

            double siHiBase = Math.min(insBase, CAP_SI_HI_2026);
            double uiBase = Math.min(insBase, getSelectedUiCap());

            si = siHiBase * RATE_SI;
            hi = siHiBase * RATE_HI;
            ui = uiBase * RATE_UI;
        }

        double totalInsurance = si + hi + ui;
        double personalDed = PERSONAL_DEDUCTION_2026;
        double dependentDed = dependents * DEPENDENT_DEDUCTION_2026;

        double taxableIncome = Math.max(0.0, salary - totalInsurance - personalDed - dependentDed - charity);
        double taxAmount = calculateTaxSimple2026(taxableIncome);
        double netSalary = Math.max(0.0, salary - totalInsurance - taxAmount);

        displayFullResults(
                netSalary, taxAmount,
                si, hi, ui,
                personalDed, dependentDed, charity,
                taxableIncome
        );
    }

    /**
     * Tính thuế TNCN lũy tiến từng phần 5 bậc theo Luật Thuế TNCN số 109/2025/QH15 (áp dụng từ 2026).
     * Bậc 1: ≤ 10 (5%), Bậc 2: 10–30 (10%), Bậc 3: 30–60 (20%), Bậc 4: 60–100 (30%), Bậc 5: > 100 (35%).
     */
    public double calculateTaxSimple2026(double taxableIncome) {
        if (taxableIncome <= 0) {
            return 0;
        }
        if (taxableIncome <= 10) {
            return taxableIncome * 0.05;
        } else if (taxableIncome <= 30) {
            return 10 * 0.05 + (taxableIncome - 10) * 0.10;
        } else if (taxableIncome <= 60) {
            return 10 * 0.05 + 20 * 0.10 + (taxableIncome - 30) * 0.20;
        } else if (taxableIncome <= 100) {
            return 10 * 0.05 + 20 * 0.10 + 30 * 0.20 + (taxableIncome - 60) * 0.30;
        } else {
            return 10 * 0.05 + 20 * 0.10 + 30 * 0.20 + 40 * 0.30 + (taxableIncome - 100) * 0.35;
        }
    }

    private double getSelectedUiCap() {
        int checkedId = rgRegion.getCheckedRadioButtonId();
        if (checkedId == R.id.rbRegion2) return CAP_UI_REGION_2;
        if (checkedId == R.id.rbRegion3) return CAP_UI_REGION_3;
        if (checkedId == R.id.rbRegion4) return CAP_UI_REGION_4;
        return CAP_UI_REGION_1;
    }

    private void displayFullResults(
            double netSalary, double taxAmount,
            double si, double hi, double ui,
            double personalDed, double dependentDed, double charityDed,
            double taxableIncome
    ) {
        String unit = getString(R.string.str_unit_million);
        double totalIns = si + hi + ui;

        txtNetSalary.setText(formatMoney(netSalary, unit));
        txtTaxAmount.setText(formatMoney(taxAmount, unit));

        txtModeBadge.setText(R.string.str_mode_full);
        txtSiValue.setText(formatMoney(si, unit));
        txtHiValue.setText(formatMoney(hi, unit));
        txtUiValue.setText(formatMoney(ui, unit));
        txtTotalInsuranceValue.setText(formatMoney(totalIns, unit));
        txtPersonalDedValue.setText(formatMoney(personalDed, unit));
        txtDependentDedValue.setText(formatMoney(dependentDed, unit));
        txtCharityDedValue.setText(formatMoney(charityDed, unit));
        txtTaxableIncomeValue.setText(formatMoney(taxableIncome, unit));

        if (cardBreakdown.getVisibility() != View.VISIBLE) {
            cardBreakdown.setAlpha(0f);
            cardBreakdown.setTranslationY(14f);
            cardBreakdown.setVisibility(View.VISIBLE);
            cardBreakdown.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(220)
                    .start();
        }
        pulseResults();
    }

    private void pulseResults() {
        layoutResults.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(75)
                .withEndAction(() -> {
                    if (!isFinishing()) {
                        layoutResults.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(110)
                                .start();
                    }
                })
                .start();
    }

    private Double parseSalaryInput() {
        String salaryStr = getText(edtSalary);
        if (salaryStr.isEmpty()) {
            tilSalary.setError(getString(R.string.str_error_salary));
            Toast.makeText(this, R.string.str_error_salary, Toast.LENGTH_SHORT).show();
            return null;
        }
        try {
            double val = Double.parseDouble(salaryStr);
            if (val < 0) {
                tilSalary.setError(getString(R.string.str_error_salary));
                return null;
            }
            tilSalary.setError(null);
            return val;
        } catch (NumberFormatException e) {
            tilSalary.setError(getString(R.string.str_error_salary));
            return null;
        }
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private int parseNonNegativeInt(String value) {
        if (value.isEmpty()) return 0;
        try {
            return Math.max(0, Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double parseNonNegativeDouble(String value) {
        if (value.isEmpty()) return 0.0;
        try {
            return Math.max(0.0, Double.parseDouble(value));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private String formatMoney(double amount, String unit) {
        return String.format(Locale.US, "%.2f %s", amount, unit);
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
}
