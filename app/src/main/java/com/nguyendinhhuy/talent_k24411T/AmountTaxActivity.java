package com.nguyendinhhuy.talent_k24411T;

import android.graphics.Color;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nguyendinhhuy.talent_k24411T.domain.TaxCalculator;
import com.nguyendinhhuy.talent_k24411T.ui.LuxuryMotionController;

import java.util.Locale;

public class AmountTaxActivity extends AppCompatActivity {

    private LuxuryMotionController motion;

    private TextInputLayout tilSalary;
    private TextInputEditText edtSalary;
    private TextInputEditText edtDependents;
    private TextView txtNetSalary;
    private TextView txtAmountTax;
    private TextView txtEffectiveRate;
    private TextView tvModeTag;
    private TextView txtBreakdownGross;
    private TextView txtBreakdownInsurance;
    private TextView txtBreakdownDeductions;
    private TextView txtBreakdownTaxable;
    private View cardTaxInput;
    private View cardTaxResult;
    private View cardTaxBreakdown;
    private View btnTaxSimple;
    private View btnTaxFull;
    private View viewTaxShimmer;
    private View btnClose;
    private View btnBackTax;
    private View btnDepMinus;
    private View btnDepPlus;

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
        startMotion();

        // Populate initial breakdown for default input values so UI opens live
        calculate(true, false);
    }

    private void addViews() {
        tilSalary = findViewById(R.id.tilSalary);
        edtSalary = findViewById(R.id.edtSalary);
        edtDependents = findViewById(R.id.edtDependents);
        txtNetSalary = findViewById(R.id.txtNetSalary);
        txtAmountTax = findViewById(R.id.txtTaxAmount);
        txtEffectiveRate = findViewById(R.id.txtEffectiveRate);
        tvModeTag = findViewById(R.id.tvModeTag);
        txtBreakdownGross = findViewById(R.id.txtBreakdownGross);
        txtBreakdownInsurance = findViewById(R.id.txtBreakdownInsurance);
        txtBreakdownDeductions = findViewById(R.id.txtBreakdownDeductions);
        txtBreakdownTaxable = findViewById(R.id.txtBreakdownTaxable);
        cardTaxInput = findViewById(R.id.cardTaxInput);
        cardTaxResult = findViewById(R.id.cardTaxResult);
        cardTaxBreakdown = findViewById(R.id.cardTaxBreakdown);
        btnTaxSimple = findViewById(R.id.btnTaxSimple);
        btnTaxFull = findViewById(R.id.btnTaxFull);
        viewTaxShimmer = findViewById(R.id.viewTaxShimmer);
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
                calculate(true, true);
                return true;
            }
            return false;
        });

        motion.bindTactilePress(0.95f, btnTaxSimple, btnTaxFull, btnClose, btnBackTax, btnDepMinus, btnDepPlus);
    }

    private void bindSalaryPreset(int chipId, long salary) {
        View chip = findViewById(chipId);
        chip.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            edtSalary.setText(String.valueOf(salary));
            tilSalary.setError(null);
            calculate(true, false);
        });
    }

    private void adjustDependents(int delta) {
        int current = parseDependents();
        int next = Math.max(0, Math.min(20, current + delta));
        edtDependents.setText(String.valueOf(next));
        btnDepPlus.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        calculate(true, false);
    }

    private void startMotion() {
        motion.startAmbient(
                findViewById(R.id.orbIndigo),
                findViewById(R.id.orbGold),
                findViewById(R.id.orbCyan),
                null
        );
        motion.playEntrance(
                null,
                new View[]{
                        findViewById(R.id.layoutTopBar),
                        findViewById(R.id.tvTaxBadge),
                        cardTaxInput,
                        cardTaxResult,
                        cardTaxBreakdown,
                        btnClose
                },
                new View[]{cardTaxInput, cardTaxResult, cardTaxBreakdown}
        );
        motion.startPeriodicShimmer(btnTaxFull, viewTaxShimmer, 1400L, 3800L, null);
    }

    public void doTaxSimple(View view) {
        calculate(false, true);
    }

    public void doTaxFull(View view) {
        calculate(true, true);
    }

    private void calculate(boolean fullMode, boolean dismissKeyboard) {
        tilSalary.setError(null);
        String rawSalary = edtSalary.getText() != null
                ? edtSalary.getText().toString().replace(",", "").replace(".", "").trim()
                : "";

        if (rawSalary.isEmpty()) {
            tilSalary.setError(getString(R.string.tax_empty_salary_error));
            motion.shake(cardTaxInput);
            return;
        }

        long salary;
        try {
            salary = Long.parseLong(rawSalary);
        } catch (NumberFormatException e) {
            tilSalary.setError(getString(R.string.tax_invalid_salary_error));
            motion.shake(cardTaxInput);
            return;
        }

        if (dismissKeyboard) {
            hideKeyboard();
        }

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
        tvModeTag.setText(result.isFullMode ? R.string.tax_mode_full : R.string.tax_mode_simple);
        txtNetSalary.setText(TaxCalculator.formatVnd(result.netSalary));
        txtAmountTax.setText(TaxCalculator.formatVnd(result.taxAmount));
        txtEffectiveRate.setText(String.format(Locale.US, "%.1f%%", result.effectiveTaxRate));

        txtBreakdownGross.setText(TaxCalculator.formatVnd(result.grossSalary));
        txtBreakdownInsurance.setText(result.totalInsurance > 0
                ? "\u2212" + TaxCalculator.formatVnd(result.totalInsurance)
                : TaxCalculator.formatVnd(0));
        txtBreakdownDeductions.setText(result.totalFamilyDeductions > 0
                ? "\u2212" + TaxCalculator.formatVnd(result.totalFamilyDeductions)
                : TaxCalculator.formatVnd(0));
        txtBreakdownTaxable.setText(TaxCalculator.formatVnd(result.taxableIncome));

        cardTaxResult.setScaleX(0.97f);
        cardTaxResult.setScaleY(0.97f);
        cardTaxResult.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220L)
                .setInterpolator(motion.getSilkEaseOut())
                .start();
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
