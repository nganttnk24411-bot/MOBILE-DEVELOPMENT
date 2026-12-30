package com.example.talent_k24411t;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class CalculatorActivity extends AppCompatActivity {

    private TextView txtFormula;
    private MaterialButton btnExitCalc;

    private double memoryValue = 0.0;
    private boolean hasMemory = false;
    private boolean justEvaluated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
        addEvents();
    }

    private void addViews() {
        // assign cell memory on RAM for txtFormula
        txtFormula = findViewById(R.id.txtFormula);
        btnExitCalc = findViewById(R.id.btnExitCalc);
    }

    private void addEvents() {
        // Anonymous Listener + AlertDialog for Close/Exit
        btnExitCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                animateKeyPress(view);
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

    // Tactile 3D keycap depression animation
    private void animateKeyPress(View view) {
        view.animate()
                .scaleX(0.92f)
                .scaleY(0.92f)
                .translationY(4f)
                .setDuration(65)
                .withEndAction(() -> {
                    if (!isFinishing()) {
                        view.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .translationY(0f)
                                .setDuration(90)
                                .start();
                    }
                })
                .start();
    }

    // Onclick XML: Handles digits 0-9, decimal '.', and operators +, −, ×, ÷
    public void inputData(View view) {
        animateKeyPress(view);
        Button btn = (Button) view;
        String input = btn.getText().toString();
        String current = txtFormula.getText().toString();
        String errorText = getString(R.string.str_calc_error);

        if (errorText.equals(current)) {
            current = "0";
        }

        boolean isOp = isOperator(input);

        if (justEvaluated) {
            justEvaluated = false;
            if (!isOp) {
                txtFormula.setText(".".equals(input) ? "0." : input);
                return;
            }
        }

        if (isOp) {
            if (current.isEmpty()) {
                current = "0";
            }
            String lastChar = current.substring(current.length() - 1);
            if (isOperator(lastChar) || ".".equals(lastChar)) {
                txtFormula.setText(current.substring(0, current.length() - 1) + input);
            } else {
                txtFormula.setText(current + input);
            }
            return;
        }

        if (".".equals(input)) {
            String lastNumber = getLastNumberSegment(current);
            if (lastNumber.contains(".")) {
                return;
            }
            if (lastNumber.isEmpty() || "-".equals(lastNumber)) {
                txtFormula.setText(current + "0.");
            } else {
                txtFormula.setText(current + ".");
            }
            return;
        }

        if ("0".equals(current)) {
            txtFormula.setText(input);
        } else {
            String lastNumber = getLastNumberSegment(current);
            if ("0".equals(lastNumber)) {
                txtFormula.setText(current.substring(0, current.length() - 1) + input);
            } else {
                txtFormula.setText(current + input);
            }
        }
    }

    public void onClearAll(View view) {
        animateKeyPress(view);
        txtFormula.setText("0");
        justEvaluated = false;
    }

    public void onClearEntry(View view) {
        animateKeyPress(view);
        String current = txtFormula.getText().toString();
        if (getString(R.string.str_calc_error).equals(current) || justEvaluated) {
            txtFormula.setText("0");
            justEvaluated = false;
            return;
        }

        int lastOpIdx = findLastBinaryOperatorIndex(current);
        if (lastOpIdx == -1) {
            txtFormula.setText("0");
        } else {
            txtFormula.setText(current.substring(0, lastOpIdx + 1));
        }
    }

    public void onBackspace(View view) {
        animateKeyPress(view);
        String current = txtFormula.getText().toString();
        if (getString(R.string.str_calc_error).equals(current) || justEvaluated) {
            txtFormula.setText("0");
            justEvaluated = false;
            return;
        }

        if (current.length() <= 1) {
            txtFormula.setText("0");
        } else {
            String next = current.substring(0, current.length() - 1);
            txtFormula.setText("-".equals(next) ? "0" : next);
        }
    }

    public void onPercent(View view) {
        animateKeyPress(view);
        Double val = evaluateCurrentDisplay();
        if (val == null) return;
        txtFormula.setText(formatNumber(val / 100.0));
        justEvaluated = true;
    }

    public void onInverse(View view) {
        animateKeyPress(view);
        Double val = evaluateCurrentDisplay();
        if (val == null) return;
        if (val == 0.0) {
            showError(R.string.str_calc_div_zero);
            return;
        }
        txtFormula.setText(formatNumber(1.0 / val));
        justEvaluated = true;
    }

    public void onSquare(View view) {
        animateKeyPress(view);
        Double val = evaluateCurrentDisplay();
        if (val == null) return;
        txtFormula.setText(formatNumber(val * val));
        justEvaluated = true;
    }

    public void onSqrt(View view) {
        animateKeyPress(view);
        Double val = evaluateCurrentDisplay();
        if (val == null) return;
        if (val < 0.0) {
            showError(R.string.str_calc_invalid_sqrt);
            return;
        }
        txtFormula.setText(formatNumber(Math.sqrt(val)));
        justEvaluated = true;
    }

    public void onToggleSign(View view) {
        animateKeyPress(view);
        String current = txtFormula.getText().toString();
        if (getString(R.string.str_calc_error).equals(current) || "0".equals(current)) return;

        int lastOpIdx = findLastBinaryOperatorIndex(current);
        if (lastOpIdx == -1) {
            txtFormula.setText(current.startsWith("-") ? current.substring(1) : ("-" + current));
        } else {
            String prefix = current.substring(0, lastOpIdx + 1);
            String numberPart = current.substring(lastOpIdx + 1);
            if (numberPart.isEmpty()) return;
            txtFormula.setText(numberPart.startsWith("-")
                    ? (prefix + numberPart.substring(1))
                    : (prefix + "-" + numberPart));
        }
        justEvaluated = false;
    }

    public void onEquals(View view) {
        animateKeyPress(view);
        Double result = evaluateCurrentDisplay();
        if (result == null) return;
        txtFormula.setText(formatNumber(result));
        justEvaluated = true;
    }

    public void onMemoryClick(View view) {
        animateKeyPress(view);
        int id = view.getId();
        if (id == R.id.textViewMC) {
            memoryValue = 0.0;
            hasMemory = false;
            Toast.makeText(this, R.string.str_calc_mem_cleared, Toast.LENGTH_SHORT).show();
        } else if (id == R.id.textViewMR) {
            if (!hasMemory) {
                Toast.makeText(this, R.string.str_calc_mem_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            String memStr = formatNumber(memoryValue);
            String current = txtFormula.getText().toString();
            if (getString(R.string.str_calc_error).equals(current) || "0".equals(current) || justEvaluated) {
                txtFormula.setText(memStr);
            } else if (isOperator(current.substring(current.length() - 1))) {
                txtFormula.setText(current + memStr);
            } else {
                txtFormula.setText(memStr);
            }
            justEvaluated = false;
        } else if (id == R.id.textViewMPlus) {
            Double val = evaluateCurrentDisplay();
            if (val == null) return;
            memoryValue += val;
            hasMemory = true;
            Toast.makeText(this, getString(R.string.str_calc_mem_value, formatNumber(memoryValue)), Toast.LENGTH_SHORT).show();
        } else if (id == R.id.textViewMMinus) {
            Double val = evaluateCurrentDisplay();
            if (val == null) return;
            memoryValue -= val;
            hasMemory = true;
            Toast.makeText(this, getString(R.string.str_calc_mem_value, formatNumber(memoryValue)), Toast.LENGTH_SHORT).show();
        } else if (id == R.id.textViewMS) {
            Double val = evaluateCurrentDisplay();
            if (val == null) return;
            memoryValue = val;
            hasMemory = true;
            Toast.makeText(this, getString(R.string.str_calc_mem_saved, formatNumber(memoryValue)), Toast.LENGTH_SHORT).show();
        } else if (id == R.id.textViewM) {
            String msg = hasMemory
                    ? getString(R.string.str_calc_mem_value, formatNumber(memoryValue))
                    : getString(R.string.str_calc_mem_empty);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        }
    }

    private Double evaluateCurrentDisplay() {
        String expr = txtFormula.getText().toString().trim();
        if (expr.isEmpty() || getString(R.string.str_calc_error).equals(expr)) {
            return 0.0;
        }

        while (!expr.isEmpty()) {
            String last = expr.substring(expr.length() - 1);
            if (isOperator(last) || ".".equals(last)) {
                expr = expr.substring(0, expr.length() - 1);
            } else {
                break;
            }
        }
        if (expr.isEmpty()) return 0.0;

        try {
            double result = evaluateExpression(expr);
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                showError(R.string.str_calc_div_zero);
                return null;
            }
            return result;
        } catch (ArithmeticException e) {
            showError(R.string.str_calc_div_zero);
            return null;
        } catch (Exception e) {
            showError(R.string.str_calc_invalid_expr);
            return null;
        }
    }

    private double evaluateExpression(String expr) {
        List<Double> numbers = new ArrayList<>();
        List<Character> operators = new ArrayList<>();

        int i = 0;
        int n = expr.length();
        while (i < n) {
            StringBuilder numBuilder = new StringBuilder();
            if (expr.charAt(i) == '-' || expr.charAt(i) == '−') {
                numBuilder.append('-');
                i++;
            }
            while (i < n && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                numBuilder.append(expr.charAt(i));
                i++;
            }
            numbers.add(Double.parseDouble(numBuilder.toString()));

            if (i < n) {
                operators.add(expr.charAt(i));
                i++;
            }
        }

        int idx = 0;
        while (idx < operators.size()) {
            char op = operators.get(idx);
            if (op == '×' || op == '*' || op == '÷' || op == '/') {
                double left = numbers.get(idx);
                double right = numbers.get(idx + 1);
                if (op == '÷' || op == '/') {
                    if (right == 0.0) throw new ArithmeticException("Divide by zero");
                    numbers.set(idx, left / right);
                } else {
                    numbers.set(idx, left * right);
                }
                numbers.remove(idx + 1);
                operators.remove(idx);
            } else {
                idx++;
            }
        }

        double total = numbers.get(0);
        for (int j = 0; j < operators.size(); j++) {
            char op = operators.get(j);
            double next = numbers.get(j + 1);
            if (op == '+') {
                total += next;
            } else if (op == '−' || op == '-') {
                total -= next;
            }
        }
        return total;
    }

    private boolean isOperator(String s) {
        return "+".equals(s) || "−".equals(s) || "-".equals(s)
                || "×".equals(s) || "*".equals(s)
                || "÷".equals(s) || "/".equals(s);
    }

    private int findLastBinaryOperatorIndex(String expr) {
        for (int i = expr.length() - 1; i > 0; i--) {
            String ch = String.valueOf(expr.charAt(i));
            if (isOperator(ch)) {
                String prev = String.valueOf(expr.charAt(i - 1));
                if (!isOperator(prev)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private String getLastNumberSegment(String expr) {
        int lastOpIdx = findLastBinaryOperatorIndex(expr);
        return lastOpIdx == -1 ? expr : expr.substring(lastOpIdx + 1);
    }

    private String formatNumber(double value) {
        double cleanVal = (value == -0.0) ? 0.0 : value;
        BigDecimal bd = BigDecimal.valueOf(cleanVal)
                .setScale(8, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        return bd.toPlainString();
    }

    private void showError(int messageResId) {
        txtFormula.setText(R.string.str_calc_error);
        justEvaluated = true;
        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();
    }
}
