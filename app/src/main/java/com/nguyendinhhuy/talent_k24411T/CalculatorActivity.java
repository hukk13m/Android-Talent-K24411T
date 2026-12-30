package com.nguyendinhhuy.talent_k24411T;

import android.graphics.Color;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.text.HtmlCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.nguyendinhhuy.talent_k24411T.domain.CalculatorEngine;

import java.math.BigDecimal;
import java.util.List;

public class CalculatorActivity extends AppCompatActivity {

    private static final int COLOR_MEM_ACTIVE = Color.WHITE;
    private static final int COLOR_MEM_DISABLED = Color.parseColor("#6A6D70");
    private static final int COLOR_ACCENT_BLUE = Color.parseColor("#4CC2FF");

    private final CalculatorEngine engine = new CalculatorEngine();

    private TextView txtFormula;
    private TextView txtExpression;
    private TextView btnMC, btnMR, btnMPlus, btnMMinus, btnMS, btnM;
    private ImageButton btnCalcKeepOn;
    private boolean keepScreenOn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(
                this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT)
        );
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        styleMathLabels();
        bindListeners();
        render(engine.getState());
    }

    private void bindViews() {
        txtFormula = findViewById(R.id.txtFormula);
        txtExpression = findViewById(R.id.txtExpression);
        btnMC = findViewById(R.id.btnMC);
        btnMR = findViewById(R.id.btnMR);
        btnMPlus = findViewById(R.id.btnMPlus);
        btnMMinus = findViewById(R.id.btnMMinus);
        btnMS = findViewById(R.id.btnMS);
        btnM = findViewById(R.id.btnM);
        btnCalcKeepOn = findViewById(R.id.btnCalcKeepOn);
    }

    private void styleMathLabels() {
        TextView btn1x = findViewById(R.id.button1x);
        TextView btnX2 = findViewById(R.id.buttonX2);
        TextView btnSqrt = findViewById(R.id.buttonSQRT);
        TextView btnNegate = findViewById(R.id.buttonNegate);

        btn1x.setText(HtmlCompat.fromHtml("<sup><small>1</small></sup>/<i>x</i>", HtmlCompat.FROM_HTML_MODE_LEGACY));
        btnX2.setText(HtmlCompat.fromHtml("<i>x</i><sup><small>2</small></sup>", HtmlCompat.FROM_HTML_MODE_LEGACY));
        btnSqrt.setText(HtmlCompat.fromHtml("<sup><small>2</small></sup>\u221A<i>x</i>", HtmlCompat.FROM_HTML_MODE_LEGACY));
        btnNegate.setText(HtmlCompat.fromHtml("<sup><small>+</small></sup>/<sub><small>\u2212</small></sub>", HtmlCompat.FROM_HTML_MODE_LEGACY));
    }

    private void bindListeners() {
        // Header actions
        findViewById(R.id.btnCalcMenu).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            finish();
        });

        btnCalcKeepOn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            keepScreenOn = !keepScreenOn;
            if (keepScreenOn) {
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                btnCalcKeepOn.setColorFilter(COLOR_ACCENT_BLUE);
                Toast.makeText(this, R.string.calc_keep_on_enabled, Toast.LENGTH_SHORT).show();
            } else {
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                btnCalcKeepOn.clearColorFilter();
                Toast.makeText(this, R.string.calc_keep_on_disabled, Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnCalcHistory).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            showHistoryDialog();
        });

        // Digits 0..9
        int[] digitIds = {
                R.id.button0, R.id.button1, R.id.button2, R.id.button3, R.id.button4,
                R.id.button5, R.id.button6, R.id.button7, R.id.button8, R.id.button9
        };
        for (int i = 0; i < digitIds.length; i++) {
            final int digit = i;
            bindKey(digitIds[i], () -> engine.inputDigit(digit));
        }

        // Basic & unary keys
        bindKey(R.id.buttonDot, engine::inputDecimal);
        bindKey(R.id.buttonNegate, engine::toggleSign);
        bindKey(R.id.buttonDEL, engine::backspace);
        bindKey(R.id.buttonCE, engine::clearEntry);
        bindKey(R.id.buttonC, engine::clearAll);
        bindKey(R.id.buttonPercent, engine::applyPercent);
        bindKey(R.id.button1x, engine::applyReciprocal);
        bindKey(R.id.buttonX2, engine::applySquare);
        bindKey(R.id.buttonSQRT, engine::applySqrt);

        // Operators
        bindKey(R.id.buttonPlus, () -> engine.applyOperator(CalculatorEngine.Operator.ADD));
        bindKey(R.id.buttonMinus, () -> engine.applyOperator(CalculatorEngine.Operator.SUBTRACT));
        bindKey(R.id.buttonNhan, () -> engine.applyOperator(CalculatorEngine.Operator.MULTIPLY));
        bindKey(R.id.buttonDiv, () -> engine.applyOperator(CalculatorEngine.Operator.DIVIDE));
        bindKey(R.id.buttonEqual, engine::evaluate);

        // Memory bar
        bindKey(R.id.btnMC, engine::memoryClear);
        bindKey(R.id.btnMR, engine::memoryRecall);
        bindKey(R.id.btnMPlus, engine::memoryAdd);
        bindKey(R.id.btnMMinus, engine::memorySubtract);
        bindKey(R.id.btnMS, engine::memoryStore);
        btnM.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            showMemoryDialog();
        });
    }

    private void bindKey(int viewId, StateAction action) {
        View view = findViewById(viewId);
        view.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            render(action.execute());
        });
    }

    private void render(CalculatorEngine.State state) {
        txtFormula.setText(state.displayText);
        txtExpression.setText(state.expressionText);

        boolean hasMem = state.hasMemory;
        setMemoryButtonEnabled(btnMC, hasMem);
        setMemoryButtonEnabled(btnMR, hasMem);
        setMemoryButtonEnabled(btnM, hasMem);
    }

    private void setMemoryButtonEnabled(TextView button, boolean enabled) {
        button.setEnabled(enabled);
        button.setTextColor(enabled ? COLOR_MEM_ACTIVE : COLOR_MEM_DISABLED);
    }

    private void showHistoryDialog() {
        List<CalculatorEngine.HistoryEntry> entries = engine.getState().history;
        if (entries.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.calc_history)
                    .setMessage(R.string.calc_history_empty)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }

        String[] items = new String[entries.size()];
        for (int i = 0; i < entries.size(); i++) {
            CalculatorEngine.HistoryEntry entry = entries.get(i);
            items[i] = entry.expression + "  " + entry.formattedResult;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.calc_history)
                .setItems(items, (dialog, which) -> render(engine.restoreFromHistory(entries.get(which))))
                .setNeutralButton(R.string.calc_clear_history, (dialog, which) -> render(engine.clearHistory()))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void showMemoryDialog() {
        List<BigDecimal> stack = engine.getState().memoryStack;
        if (stack.isEmpty()) return;

        String[] items = new String[stack.size()];
        for (int i = 0; i < stack.size(); i++) {
            items[i] = CalculatorEngine.formatNumber(stack.get(i));
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.calc_memory)
                .setItems(items, (dialog, which) -> {
                    CalculatorEngine.HistoryEntry fakeEntry = new CalculatorEngine.HistoryEntry(
                            "",
                            items[which],
                            stack.get(which)
                    );
                    render(engine.restoreFromHistory(fakeEntry));
                })
                .setNeutralButton(R.string.calc_clear_memory, (dialog, which) -> render(engine.memoryClear()))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private interface StateAction {
        CalculatorEngine.State execute();
    }
}
