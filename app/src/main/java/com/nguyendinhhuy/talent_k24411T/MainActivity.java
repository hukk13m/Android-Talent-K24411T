package com.nguyendinhhuy.talent_k24411T;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private MaterialCardView cardMale, cardFemale;
    private TextInputLayout tilHeight, tilWeight;
    private TextInputEditText etHeight, etWeight;
    private MaterialButton btnCalculate;
    private MaterialCardView cardResult;
    private TextView tvBmiValue, tvBmiStatus, tvBmiAdvice;
    private NestedScrollView nestedScrollView;

    private boolean isMale = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
    }

    private void initViews() {
        nestedScrollView = findViewById(R.id.main);
        cardMale = findViewById(R.id.cardMale);
        cardFemale = findViewById(R.id.cardFemale);
        tilHeight = findViewById(R.id.tilHeight);
        tilWeight = findViewById(R.id.tilWeight);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        cardResult = findViewById(R.id.cardResult);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvBmiStatus = findViewById(R.id.tvBmiStatus);
        tvBmiAdvice = findViewById(R.id.tvBmiAdvice);
    }

    private void setupListeners() {
        cardMale.setOnClickListener(v -> selectGender(true));
        cardFemale.setOnClickListener(v -> selectGender(false));
        btnCalculate.setOnClickListener(v -> calculateBMI());
    }

    private void selectGender(boolean male) {
        isMale = male;

        if (isMale) {
            cardMale.setCardBackgroundColor(ContextCompat.getColor(this, R.color.gender_selected_bg));
            cardMale.setStrokeColor(ContextCompat.getColor(this, R.color.gender_selected_stroke));
            cardMale.setStrokeWidth(dpToPx(2));

            cardFemale.setCardBackgroundColor(ContextCompat.getColor(this, R.color.gender_unselected_bg));
            cardFemale.setStrokeColor(ContextCompat.getColor(this, R.color.gender_unselected_stroke));
            cardFemale.setStrokeWidth(dpToPx(1));
        } else {
            cardFemale.setCardBackgroundColor(ContextCompat.getColor(this, R.color.gender_selected_bg));
            cardFemale.setStrokeColor(ContextCompat.getColor(this, R.color.gender_selected_stroke));
            cardFemale.setStrokeWidth(dpToPx(2));

            cardMale.setCardBackgroundColor(ContextCompat.getColor(this, R.color.gender_unselected_bg));
            cardMale.setStrokeColor(ContextCompat.getColor(this, R.color.gender_unselected_stroke));
            cardMale.setStrokeWidth(dpToPx(1));
        }
    }

    private void calculateBMI() {
        tilHeight.setError(null);
        tilWeight.setError(null);

        String heightStr = etHeight.getText() != null ? etHeight.getText().toString().trim() : "";
        String weightStr = etWeight.getText() != null ? etWeight.getText().toString().trim() : "";

        boolean hasError = false;

        if (heightStr.isEmpty()) {
            tilHeight.setError(getString(R.string.error_invalid_input));
            hasError = true;
        }

        if (weightStr.isEmpty()) {
            tilWeight.setError(getString(R.string.error_invalid_input));
            hasError = true;
        }

        if (hasError) return;

        try {
            double heightCm = Double.parseDouble(heightStr);
            double weightKg = Double.parseDouble(weightStr);

            if (heightCm <= 0) {
                tilHeight.setError(getString(R.string.error_zero_height));
                return;
            }

            if (weightKg <= 0) {
                tilWeight.setError(getString(R.string.error_zero_weight));
                return;
            }

            hideKeyboard();

            double heightMeter = heightCm / 100.0;
            double bmi = weightKg / (heightMeter * heightMeter);

            displayResult(bmi);

        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_invalid_input), Toast.LENGTH_SHORT).show();
        }
    }

    private void displayResult(double bmi) {
        tvBmiValue.setText(String.format(Locale.getDefault(), "%.1f", bmi));

        String status;
        String advice;
        int statusColor;

        if (bmi < 18.5) {
            status = getString(R.string.bmi_status_underweight);
            statusColor = ContextCompat.getColor(this, R.color.bmi_underweight);
            advice = getString(R.string.bmi_advice_underweight);
        } else if (bmi < 24.9) {
            status = getString(R.string.bmi_status_normal);
            statusColor = ContextCompat.getColor(this, R.color.bmi_normal);
            advice = getString(R.string.bmi_advice_normal);
        } else if (bmi < 29.9) {
            status = getString(R.string.bmi_status_overweight);
            statusColor = ContextCompat.getColor(this, R.color.bmi_overweight);
            advice = getString(R.string.bmi_advice_overweight);
        } else {
            status = getString(R.string.bmi_status_obese);
            statusColor = ContextCompat.getColor(this, R.color.bmi_obese);
            advice = getString(R.string.bmi_advice_obese);
        }

        tvBmiStatus.setText(status);
        tvBmiAdvice.setText(advice);

        // Update badge background color dynamically
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dpToPx(20));
        drawable.setColor(statusColor);
        tvBmiStatus.setBackground(drawable);

        cardResult.setVisibility(View.VISIBLE);

        // Smooth scroll down to result card
        nestedScrollView.post(() -> nestedScrollView.smoothScrollTo(0, cardResult.getTop()));
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}