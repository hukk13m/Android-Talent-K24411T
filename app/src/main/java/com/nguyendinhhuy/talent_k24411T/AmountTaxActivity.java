package com.nguyendinhhuy.talent_k24411T;

import android.graphics.Color;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.nguyendinhhuy.talent_k24411T.domain.TaxCalculator;
import com.nguyendinhhuy.talent_k24411T.ui.LuxuryMotionController;
import com.nguyendinhhuy.talent_k24411T.ui.TaxProgressChartView;

import java.util.Locale;

public class AmountTaxActivity extends AppCompatActivity {

    private LuxuryMotionController motion;

    private EditText edtSalary;
    private EditText edtDependents;
    private TextView txtNetSalary;
    private TextView txtAmountTax;
    private TextView txtEffectiveRate;
    private TextView txtNetRatioPercent;
    private TextView tvModeTag;
    private TextView txtCardTaxOutflow;
    private TextView txtBreakdownInsurance;
    private TextView txtBreakdownDeductions;
    private TextView txtBreakdownTaxable;
    private TaxProgressChartView taxChartView;
    private View cardTaxInput;
    private View cardTaxResult;
    private View cardTaxBreakdown;
    private View btnTaxSimple;
    private View btnTaxFull;
    private View btnClose;
    private View btnBackTax;
    private View btnDepMinus;
    private View btnDepPlus;

    private boolean isFullMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(
                this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT)
        );
        setContentView(R.layout.activity_amount_tax);

        View scrollContainer = findViewById(R.id.scrollContainer);
        ViewCompat.setOnApplyWindowInsetsListener(scrollContainer, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomInset = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomInset);
            return insets;
        });

        motion = new LuxuryMotionController(this);
        addViews();
        addEvents();
        motion.playEntrance(
                null,
                new View[]{
                        findViewById(R.id.layoutTopBar),
                        cardTaxResult,
                        taxChartView,
                        cardTaxBreakdown,
                        cardTaxInput,
                        btnClose
                },
                new View[]{cardTaxResult, cardTaxBreakdown, cardTaxInput}
        );

        calculate(true, false);
    }

    private void addViews() {
        edtSalary = findViewById(R.id.edtSalary);
        edtDependents = findViewById(R.id.edtDependents);
        txtNetSalary = findViewById(R.id.txtNetSalary);
        txtAmountTax = findViewById(R.id.txtTaxAmount);
        txtEffectiveRate = findViewById(R.id.txtEffectiveRate);
        txtNetRatioPercent = findViewById(R.id.txtNetRatioPercent);
        tvModeTag = findViewById(R.id.tvModeTag);
        txtCardTaxOutflow = findViewById(R.id.txtCardTaxOutflow);
        txtBreakdownInsurance = findViewById(R.id.txtBreakdownInsurance);
        txtBreakdownDeductions = findViewById(R.id.txtBreakdownDeductions);
        txtBreakdownTaxable = findViewById(R.id.txtBreakdownTaxable);
        taxChartView = findViewById(R.id.taxChartView);
        cardTaxInput = findViewById(R.id.cardTaxInput);
        cardTaxResult = findViewById(R.id.cardTaxResult);
        cardTaxBreakdown = findViewById(R.id.cardTaxBreakdown);
        btnTaxSimple = findViewById(R.id.btnTaxSimple);
        btnTaxFull = findViewById(R.id.btnTaxFull);
        btnClose = findViewById(R.id.btnClose);
        btnBackTax = findViewById(R.id.btnBackTax);
        btnDepMinus = findViewById(R.id.btnDepMinus);
        btnDepPlus = findViewById(R.id.btnDepPlus);
    }

    private void addEvents() {
        btnTaxSimple.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            calculate(false, true);
        });

        btnTaxFull.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            calculate(true, true);
        });

        tvModeTag.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            calculate(!isFullMode, false);
        });

        btnClose.setOnClickListener(v -> processCloseActivity());
        btnBackTax.setOnClickListener(v -> processCloseActivity());

        bindSalaryPreset(R.id.chipSalary15, 15_000_000L);
        bindSalaryPreset(R.id.chipSalary30, 30_000_000L);
        bindSalaryPreset(R.id.chipSalary50, 50_000_000L);
        bindSalaryPreset(R.id.chipSalary80, 80_000_000L);

        btnDepMinus.setOnClickListener(v -> adjustDependents(-1));
        btnDepPlus.setOnClickListener(v -> adjustDependents(1));

        edtDependents.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculate(isFullMode, true);
                return true;
            }
            return false;
        });

        motion.bindTactilePress(0.96f, btnTaxSimple, btnTaxFull, btnClose, tvModeTag, btnDepMinus, btnDepPlus);
    }

    private void bindSalaryPreset(int chipId, long salary) {
        View chip = findViewById(chipId);
        chip.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            edtSalary.setText(String.valueOf(salary));
            calculate(isFullMode, false);
        });
    }

    private void adjustDependents(int delta) {
        int current = parseDependents();
        int next = Math.max(0, Math.min(20, current + delta));
        edtDependents.setText(String.valueOf(next));
        btnDepPlus.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        calculate(true, false);
    }

    public void doTaxSimple(View view) {
        calculate(false, true);
    }

    public void doTaxFull(View view) {
        calculate(true, true);
    }

    private void calculate(boolean fullMode, boolean dismissKeyboard) {
        String rawSalary = edtSalary.getText() != null
                ? edtSalary.getText().toString().replace(",", "").replace(".", "").trim()
                : "";

        if (rawSalary.isEmpty()) {
            Toast.makeText(this, R.string.tax_empty_salary_error, Toast.LENGTH_SHORT).show();
            motion.shake(cardTaxInput);
            return;
        }

        long salary;
        try {
            salary = Long.parseLong(rawSalary);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.tax_invalid_salary_error, Toast.LENGTH_SHORT).show();
            motion.shake(cardTaxInput);
            return;
        }

        if (dismissKeyboard) {
            hideKeyboard();
        }

        isFullMode = fullMode;
        int dependents = parseDependents();
        TaxCalculator.TaxResult result = fullMode
                ? TaxCalculator.calculateFull(salary, dependents)
                : TaxCalculator.calculateSimple(salary);

        renderResult(result);
    }

    private int parseDependents() {
        String raw = edtDependents.getText() != null ? edtDependents.getText().toString().trim() : "0";
        if (raw.isEmpty()) return 0;
        try {
            return Math.max(0, Integer.parseInt(raw));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void renderResult(TaxCalculator.TaxResult result) {
        String modeLabel = getString(result.isFullMode ? R.string.tax_mode_full : R.string.tax_mode_simple);
        tvModeTag.setText(modeLabel + " \u25BE");

        txtNetSalary.setText(TaxCalculator.formatVnd(result.netSalary));
        txtAmountTax.setText(TaxCalculator.formatVnd(result.taxAmount));
        txtEffectiveRate.setText(String.format(Locale.US, "Tax %.1f%%", result.effectiveTaxRate));

        double netPct = result.grossSalary > 0
                ? (result.netSalary * 100.0) / result.grossSalary
                : 0.0;
        txtNetRatioPercent.setText(String.format(Locale.US, "%.1f%%", netPct));
        taxChartView.setChartData((float) (netPct / 100.0), formatCompactVnd(result.taxAmount));

        txtCardTaxOutflow.setText("\u2212" + TaxCalculator.formatVnd(result.taxAmount) + " \u2197");
        txtBreakdownTaxable.setText(TaxCalculator.formatVnd(result.taxableIncome));

        txtBreakdownInsurance.setText(result.totalInsurance > 0
                ? "\u2212" + TaxCalculator.formatVnd(result.totalInsurance) + " \u2197"
                : TaxCalculator.formatVnd(0));
        txtBreakdownDeductions.setText(TaxCalculator.formatVnd(result.totalFamilyDeductions));

        cardTaxResult.setScaleX(0.98f);
        cardTaxResult.setScaleY(0.98f);
        cardTaxResult.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(200L)
                .setInterpolator(motion.getSilkEaseOut())
                .start();
    }

    private static String formatCompactVnd(long amount) {
        if (amount >= 1_000_000L) {
            return String.format(Locale.US, "%.1fM \u20AB", amount / 1_000_000.0);
        }
        if (amount >= 1_000L) {
            return String.format(Locale.US, "%.0fK \u20AB", amount / 1_000.0);
        }
        return amount + " \u20AB";
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(getResources().getText(R.string.str_ask_for_close));
        builder.setPositiveButton(R.string.str_say_yes, (dialog, which) -> finish());
        builder.setNegativeButton(R.string.str_say_no, (dialog, which) -> dialog.cancel());
        builder.setIcon(R.drawable.ic_ecommerce);
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
